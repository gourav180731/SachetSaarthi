import { useState, useRef, useCallback } from 'react';
import { voiceService } from '../services/voiceService';

export interface AudioPlayerState {
  isPlaying: boolean;
  activeId: string | null;
  provider: 'Sachet TTS' | 'Browser Voice' | null;
  playText: (id: string, text: string, lang?: string) => Promise<void>;
  playBase64: (id: string, base64: string) => void;
  queueChunk: (base64Chunk: string, turnSequence?: number) => void;
  clearQueue: () => void;
  stop: () => void;
}

export function useAudioPlayer(): AudioPlayerState {
  const [isPlaying, setIsPlaying] = useState<boolean>(false);
  const [activeId, setActiveId] = useState<string | null>(null);
  const [provider, setProvider] = useState<'Sachet TTS' | 'Browser Voice' | null>(null);

  const audioRef = useRef<HTMLAudioElement | null>(null);
  const objectUrlRef = useRef<string | null>(null);
  const chunkQueueRef = useRef<string[]>([]);
  const isProcessingQueueRef = useRef<boolean>(false);

  const playNextChunk = useCallback(() => {
    if (chunkQueueRef.current.length === 0) {
      isProcessingQueueRef.current = false;
      setIsPlaying(false);
      setActiveId(null);
      setProvider(null);
      return;
    }

    const nextBase64 = chunkQueueRef.current.shift()!;
    isProcessingQueueRef.current = true;
    setIsPlaying(true);
    setProvider('Sachet TTS');

    try {
      const audio = new Audio(`data:audio/wav;base64,${nextBase64}`);
      audioRef.current = audio;

      audio.onended = () => {
        playNextChunk();
      };

      audio.onerror = () => {
        playNextChunk();
      };

      audio.play().catch(() => {
        playNextChunk();
      });
    } catch {
      playNextChunk();
    }
  }, []);

  const queueChunk = useCallback(
    (base64Chunk: string, turnSequence: number = 0) => {
      chunkQueueRef.current.push(base64Chunk);
      setActiveId(`turn-${turnSequence}`);
      if (!isProcessingQueueRef.current) {
        playNextChunk();
      }
    },
    [playNextChunk]
  );

  const clearQueue = useCallback(() => {
    chunkQueueRef.current = [];
    isProcessingQueueRef.current = false;
    if (audioRef.current) {
      audioRef.current.pause();
      audioRef.current.currentTime = 0;
      audioRef.current = null;
    }
    if (objectUrlRef.current) {
      URL.revokeObjectURL(objectUrlRef.current);
      objectUrlRef.current = null;
    }
    if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
      window.speechSynthesis.cancel();
    }
    setIsPlaying(false);
    setActiveId(null);
    setProvider(null);
  }, []);

  const stop = useCallback(() => {
    clearQueue();
  }, [clearQueue]);

  const playSpeechSynthesis = useCallback(
    (id: string, text: string, lang: string = 'hi') => {
      if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
        stop();
        const utterance = new SpeechSynthesisUtterance(text);
        if (lang === 'hi' || lang === 'mai') {
          utterance.lang = 'hi-IN';
        } else {
          utterance.lang = 'en-IN';
        }

        utterance.onend = () => {
          setIsPlaying(false);
          setActiveId(null);
          setProvider(null);
        };
        utterance.onerror = () => {
          setIsPlaying(false);
          setActiveId(null);
          setProvider(null);
        };

        setIsPlaying(true);
        setActiveId(id);
        setProvider('Browser Voice');
        window.speechSynthesis.speak(utterance);
      }
    },
    [stop]
  );

  const playBlob = useCallback(
    (id: string, blob: Blob) => {
      stop();
      const url = URL.createObjectURL(blob);
      objectUrlRef.current = url;
      const audio = new Audio(url);
      audioRef.current = audio;

      audio.onended = () => {
        stop();
      };
      audio.onerror = () => {
        stop();
      };

      setIsPlaying(true);
      setActiveId(id);
      setProvider('Sachet TTS');
      audio.play().catch(() => stop());
    },
    [stop]
  );

  const playBase64 = useCallback(
    (id: string, base64: string) => {
      stop();
      const audio = new Audio(`data:audio/wav;base64,${base64}`);
      audioRef.current = audio;

      audio.onended = () => {
        stop();
      };
      audio.onerror = () => {
        stop();
      };

      setIsPlaying(true);
      setActiveId(id);
      setProvider('Sachet TTS');
      audio.play().catch(() => stop());
    },
    [stop]
  );

  const playText = useCallback(
    async (id: string, text: string, lang: string = 'hi') => {
      if (activeId === id && isPlaying) {
        stop();
        return;
      }

      try {
        const blob = await voiceService.speakText(text, lang, 1.0);
        if (blob && blob.size > 0) {
          playBlob(id, blob);
          return;
        }
      } catch {
        // Fallback to browser Web Speech API
      }
      playSpeechSynthesis(id, text, lang);
    },
    [activeId, isPlaying, playBlob, playSpeechSynthesis, stop]
  );

  return {
    isPlaying,
    activeId,
    provider,
    playText,
    playBase64,
    queueChunk,
    clearQueue,
    stop,
  };
}
