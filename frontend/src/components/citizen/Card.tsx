import React, { useState, useRef } from 'react';
import { BootstrapIcon } from '../common/BootstrapIcon';

export interface CardProps {
  title?: string;
  placeholder?: string;
  onSendMessage?: (message: string, attachedFile?: File | null) => void;
  onClose?: () => void;
  onOpenVoice?: () => void;
  isSubmitting?: boolean;
  children?: React.ReactNode;
  headerActions?: React.ReactNode;
}

export const Card: React.FC<CardProps> = ({
  title = 'Send message to SachetSaarthi AI',
  placeholder = 'Write a message or ask an emergency question...',
  onSendMessage,
  onClose,
  onOpenVoice,
  isSubmitting = false,
  children,
  headerActions,
}) => {
  const [content, setContent] = useState('');
  const [attachedFile, setAttachedFile] = useState<File | null>(null);
  const [previewUrl, setPreviewUrl] = useState<string | null>(null);
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files[0]) {
      const file = e.target.files[0];
      setAttachedFile(file);
      if (file.type.startsWith('image/')) {
        setPreviewUrl(URL.createObjectURL(file));
      } else {
        setPreviewUrl(null);
      }
    }
  };

  const removeAttachment = () => {
    if (previewUrl) {
      URL.revokeObjectURL(previewUrl);
    }
    setAttachedFile(null);
    setPreviewUrl(null);
    if (fileInputRef.current) {
      fileInputRef.current.value = '';
    }
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!content.trim() && !attachedFile) return;
    if (onSendMessage) {
      onSendMessage(content.trim(), attachedFile);
    }
    setContent('');
    removeAttachment();
  };

  const handleKeyDown = (e: React.KeyboardEvent<HTMLTextAreaElement>) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSubmit(e);
    }
  };

  return (
    <div className="card-outer-wrapper">
      <div className="card-inner-container">
        <div className="assistant-card">
          {/* Header */}
          <div className="assistant-card-header">
            <div className="assistant-card-title-group">
              <div className="assistant-avatar-badge">
                <img
                  src="/sachetsaarthi-icon.png"
                  alt="sachetSaarthi AI Logo"
                  className="assistant-avatar-img"
                />
              </div>
              <div>
                <h2 className="assistant-card-title">{title}</h2>
                <span className="assistant-card-status">
                  <span className="status-dot-pulse" />
                  Official NDMA Disaster Knowledge Connected
                </span>
              </div>
            </div>

            <div className="assistant-card-header-actions">
              {headerActions}
              {onClose && (
                <button
                  type="button"
                  onClick={onClose}
                  className="card-btn-close"
                  aria-label="Close"
                >
                  <BootstrapIcon name="x-lg" size={15} />
                </button>
              )}
            </div>
          </div>

          {/* Children / Chat Body Viewport */}
          {children && <div className="assistant-card-body">{children}</div>}

          {/* Form Composer */}
          <form onSubmit={handleSubmit} className="assistant-card-composer">
            <div className="composer-relative-box">
              {/* Attachment Preview Chip */}
              {attachedFile && (
                <div className="attachment-preview-chip">
                  {previewUrl ? (
                    <img
                      src={previewUrl}
                      alt="Attachment Preview"
                      className="attachment-thumb"
                    />
                  ) : (
                    <BootstrapIcon name="paperclip" size={15} className="text-secondary" />
                  )}
                  <span className="attachment-name">{attachedFile.name}</span>
                  <button
                    type="button"
                    onClick={removeAttachment}
                    className="attachment-btn-remove"
                    aria-label="Remove attachment"
                  >
                    <BootstrapIcon name="x-lg" size={12} />
                  </button>
                </div>
              )}

              <textarea
                name="content"
                id="hs-textarea-ex-2"
                className="composer-textarea"
                placeholder={placeholder}
                value={content}
                onChange={(e) => setContent(e.target.value)}
                onKeyDown={handleKeyDown}
                disabled={isSubmitting}
                rows={3}
                required={!attachedFile}
              />

              {/* Bottom Inset Toolbar */}
              <div className="composer-toolbar">
                <div className="composer-toolbar-left">
                  {/* Photo / Image Upload */}
                  <button
                    type="button"
                    className="composer-icon-btn"
                    title="Attach emergency image/photo"
                    onClick={() => fileInputRef.current?.click()}
                  >
                    <BootstrapIcon name="image" size={18} />
                  </button>
                  <input
                    ref={fileInputRef}
                    id="image"
                    type="file"
                    accept="image/*,.pdf,.doc,.docx"
                    className="hidden-file-input"
                    onChange={handleFileChange}
                    style={{ display: 'none' }}
                  />

                  {/* Attachment / Paperclip */}
                  <button
                    type="button"
                    className="composer-icon-btn"
                    title="Attach document or checklist"
                    onClick={() => fileInputRef.current?.click()}
                  >
                    <BootstrapIcon name="paperclip" size={18} />
                  </button>

                  {/* Emergency Quick Info */}
                  <button
                    type="button"
                    className="composer-icon-btn"
                    title="Verified NDMA Guidelines"
                    onClick={() =>
                      setContent((prev) =>
                        prev
                          ? `${prev} [NDMA Safety Guidelines]`
                          : 'NDMA Safety Guidelines: '
                      )
                    }
                  >
                    <BootstrapIcon name="shield-check" size={18} />
                  </button>
                </div>

                <div className="composer-toolbar-right">
                  {/* Voice Assistant Switch */}
                  {onOpenVoice && (
                    <button
                      type="button"
                      className="composer-icon-btn btn-mic"
                      onClick={onOpenVoice}
                      title="Speak your question using Voice Assistant"
                      aria-label="Open Voice Assistant"
                    >
                      <BootstrapIcon name="mic-fill" size={18} />
                    </button>
                  )}

                  {/* Send Button */}
                  <button
                    type="submit"
                    className="composer-send-btn"
                    disabled={(!content.trim() && !attachedFile) || isSubmitting}
                    aria-label="Send message"
                  >
                    <BootstrapIcon name="send-fill" size={15} />
                  </button>
                </div>
              </div>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default Card;
