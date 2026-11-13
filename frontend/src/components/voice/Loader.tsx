import React from 'react';

export interface LoaderProps {
  text?: string;
  className?: string;
  onClick?: () => void;
  disabled?: boolean;
  ariaLabel?: string;
}

export const Loader: React.FC<LoaderProps> = ({
  text = 'Generating',
  className = '',
  onClick,
  disabled = false,
  ariaLabel,
}) => {
  const letters = text.split('');

  const handleClick = () => {
    if (!disabled && onClick) {
      onClick();
    }
  };

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (!disabled && onClick && (e.key === 'Enter' || e.key === ' ')) {
      e.preventDefault();
      onClick();
    }
  };

  return (
    <div
      className={`loader-wrapper ${onClick ? 'interactive' : ''} ${className}`}
      onClick={handleClick}
      onKeyDown={handleKeyDown}
      role={onClick ? 'button' : 'status'}
      tabIndex={onClick && !disabled ? 0 : undefined}
      aria-label={ariaLabel || text}
      aria-disabled={disabled}
    >
      {letters.map((char, index) => (
        <span
          key={`${char}-${index}`}
          className="loader-letter"
          style={{ animationDelay: `${(index * 0.1).toFixed(1)}s` }}
        >
          {char === ' ' ? '\u00A0' : char}
        </span>
      ))}
      <div className="loader" />
    </div>
  );
};

export default Loader;
