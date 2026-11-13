import React from 'react';

/**
 * Validated Bootstrap Icon identifiers for SachetSaarthi.
 * Official Reference: https://icons.getbootstrap.com/
 */
export type BootstrapIconName =
  // Main Navigation & Application
  | 'house'
  | 'house-fill'
  | 'house-door'
  | 'house-door-fill'
  | 'grid'
  | 'grid-fill'
  | 'layout-text-window'
  | 'layout-sidebar'
  | 'speedometer2'
  | 'menu-button-wide'
  | 'list'
  | 'gear'
  | 'gear-fill'
  | 'person'
  | 'person-circle'
  | 'person-fill'
  | 'box-arrow-right'
  | 'box-arrow-in-right'
  | 'box-arrow-up-right'
  // Emergency Alerts & Warning System
  | 'exclamation-triangle'
  | 'exclamation-triangle-fill'
  | 'exclamation-circle'
  | 'exclamation-circle-fill'
  | 'exclamation-diamond'
  | 'exclamation-diamond-fill'
  | 'bell'
  | 'bell-fill'
  | 'broadcast'
  | 'broadcast-pin'
  | 'megaphone'
  | 'megaphone-fill'
  | 'shield-exclamation'
  | 'shield-check'
  | 'shield-lock'
  | 'shield-shaded'
  | 'clock-history'
  | 'clock'
  | 'check-circle'
  | 'check-circle-fill'
  | 'x-circle'
  | 'x-circle-fill'
  | 'info-circle'
  | 'info-circle-fill'
  // AI Assistant & Conversations
  | 'robot'
  | 'chat-dots'
  | 'chat-dots-fill'
  | 'chat-left-text'
  | 'chat-left-text-fill'
  | 'chat-square-text'
  | 'chat-square-dots'
  | 'stars'
  | 'magic'
  | 'send'
  | 'send-fill'
  // Voice Assistant & Audio Controls
  | 'mic'
  | 'mic-fill'
  | 'mic-mute'
  | 'mic-mute-fill'
  | 'soundwave'
  | 'volume-up'
  | 'volume-up-fill'
  | 'volume-down'
  | 'volume-mute'
  | 'volume-mute-fill'
  | 'translate'
  | 'headset'
  | 'record-circle'
  | 'record-circle-fill'
  | 'pause-circle'
  | 'pause-circle-fill'
  | 'play-circle'
  | 'play-circle-fill'
  | 'stop-circle'
  | 'stop-circle-fill'
  | 'telephone'
  | 'telephone-fill'
  | 'telephone-outbound'
  | 'telephone-forward'
  | 'keyboard'
  | 'sliders'
  | 'sliders2'
  // Disaster Management & Hazard Categories
  | 'cloud-lightning-rain'
  | 'cloud-lightning-rain-fill'
  | 'cloud-rain-heavy'
  | 'cloud-rain-heavy-fill'
  | 'cloud-lightning'
  | 'cloud-hail'
  | 'water'
  | 'tsunami'
  | 'wind'
  | 'tornado'
  | 'fire'
  | 'flame'
  | 'tree'
  | 'tree-fill'
  | 'thermometer-half'
  | 'thermometer-sun'
  | 'thermometer-high'
  | 'house-exclamation'
  | 'sign-stop'
  // Safety, Emergency Guidance & First Aid
  | 'heart-pulse'
  | 'heart-pulse-fill'
  | 'bandaid'
  | 'bandaid-fill'
  | 'hospital'
  | 'hospital-fill'
  | 'life-preserver'
  | 'person-raised-hand'
  | 'person-fill-exclamation'
  | 'hand-thumbs-up'
  // Knowledge Base & Documents
  | 'file-earmark-text'
  | 'file-earmark-text-fill'
  | 'file-earmark-pdf'
  | 'file-earmark-pdf-fill'
  | 'file-earmark'
  | 'folder'
  | 'folder-fill'
  | 'folder2-open'
  | 'book'
  | 'book-fill'
  | 'journal-text'
  | 'cloud-arrow-up'
  | 'download'
  | 'upload'
  | 'database'
  | 'collection'
  | 'clipboard-check'
  // Location & Geography
  | 'geo-alt'
  | 'geo-alt-fill'
  | 'pin-map'
  | 'pin-map-fill'
  | 'map'
  | 'map-fill'
  | 'compass'
  | 'crosshair'
  | 'signpost'
  | 'signpost-split'
  | 'globe'
  | 'globe2'
  | 'layers'
  | 'layers-fill'
  // Admin, Analytics & Monitoring
  | 'graph-up'
  | 'graph-up-arrow'
  | 'bar-chart'
  | 'bar-chart-fill'
  | 'pie-chart'
  | 'pie-chart-fill'
  | 'activity'
  | 'clipboard-data'
  | 'server'
  | 'cpu'
  | 'speedometer'
  | 'person-gear'
  | 'people'
  | 'people-fill'
  // General Interface Controls
  | 'search'
  | 'funnel'
  | 'funnel-fill'
  | 'plus'
  | 'plus-lg'
  | 'dash'
  | 'dash-lg'
  | 'x-lg'
  | 'x'
  | 'check-lg'
  | 'check'
  | 'check2'
  | 'pencil'
  | 'pencil-square'
  | 'trash'
  | 'trash-fill'
  | 'three-dots'
  | 'three-dots-vertical'
  | 'arrow-right'
  | 'arrow-left'
  | 'chevron-down'
  | 'chevron-right'
  | 'chevron-up'
  | 'chevron-left'
  | 'eye'
  | 'eye-slash'
  | 'wifi'
  | 'wifi-off'
  | 'sun'
  | 'sun-fill'
  | 'moon'
  | 'moon-stars'
  | 'moon-fill'
  | 'lightning'
  | 'lightning-fill'
  | 'arrow-repeat'
  | 'arrow-counterclockwise'
  | 'paperclip'
  | 'image'
  | 'emoji-smile'
  | 'copy'
  | 'zoom-in'
  | 'zoom-out'
  | 'question-circle'
  | 'question-circle-fill'
  | string;

export interface BootstrapIconProps extends React.HTMLAttributes<HTMLElement> {
  name: BootstrapIconName;
  size?: number | string;
  color?: string;
  className?: string;
  title?: string;
  'aria-hidden'?: boolean | 'true' | 'false';
  'aria-label'?: string;
}

/**
 * Reusable, accessible, offline-first Bootstrap Icon Component for SachetSaarthi.
 * Inherits currentColor by default, scales reliably, and properly handles accessibility.
 */
export const BootstrapIcon: React.FC<BootstrapIconProps> = ({
  name,
  size = 18,
  color,
  className = '',
  title,
  'aria-hidden': ariaHidden,
  'aria-label': ariaLabel,
  style,
  ...rest
}) => {
  // If no label or title is provided, the icon is purely decorative -> hide from screen readers
  const isDecorative = ariaHidden !== undefined ? ariaHidden : !ariaLabel && !title;

  const iconStyle: React.CSSProperties = {
    fontSize: typeof size === 'number' ? `${size}px` : size,
    lineHeight: 1,
    verticalAlign: '-0.125em',
    color: color || undefined,
    display: 'inline-block',
    ...style,
  };

  return (
    <i
      className={`bi bi-${name} ${className}`.trim()}
      style={iconStyle}
      role={isDecorative ? undefined : 'img'}
      aria-hidden={isDecorative ? true : undefined}
      aria-label={ariaLabel || title}
      title={title}
      {...rest}
    />
  );
};

export default BootstrapIcon;

/**
 * Centralized Hazard to Bootstrap Icon Mapper.
 * Maps NDMA / CAP hazard categories to precise, recognizable Bootstrap Icons.
 */
export const getHazardIconName = (hazardCategory?: string): BootstrapIconName => {
  if (!hazardCategory) return 'exclamation-triangle';
  const cat = hazardCategory.toLowerCase().trim();

  if (cat.includes('flood') || cat.includes('water') || cat.includes('inundation') || cat.includes('बाढ़')) {
    return 'water';
  }
  if (cat.includes('cyclone') || cat.includes('storm') || cat.includes('tornado') || cat.includes('तूफान')) {
    return 'tornado';
  }
  if (cat.includes('earthquake') || cat.includes('tremor') || cat.includes('भूकंप')) {
    return 'tsunami'; // Or geo-alt / house-exclamation
  }
  if (cat.includes('rain') || cat.includes('monsoon') || cat.includes('बारिश') || cat.includes('वर्षा')) {
    return 'cloud-rain-heavy-fill';
  }
  if (cat.includes('lightning') || cat.includes('thunder') || cat.includes('बिजली')) {
    return 'cloud-lightning-rain-fill';
  }
  if (cat.includes('fire') || cat.includes('forest') || cat.includes('आग') || cat.includes('अग्नि')) {
    return 'fire';
  }
  if (cat.includes('heat') || cat.includes('wave') || cat.includes('लू')) {
    return 'thermometer-sun';
  }
  if (cat.includes('cold') || cat.includes('snow') || cat.includes('शीतलहर')) {
    return 'thermometer-high';
  }
  if (cat.includes('landslide') || cat.includes('भूस्खलन')) {
    return 'sign-stop';
  }
  if (cat.includes('biological') || cat.includes('epidemic') || cat.includes('कोविड')) {
    return 'shield-exclamation';
  }
  return 'exclamation-triangle-fill';
};

/**
 * Centralized Severity to Bootstrap Icon Mapper.
 */
export const getSeverityIconName = (severity?: string): BootstrapIconName => {
  switch (severity?.toLowerCase()) {
    case 'extreme':
      return 'exclamation-diamond-fill';
    case 'severe':
      return 'exclamation-triangle-fill';
    case 'moderate':
      return 'exclamation-circle-fill';
    case 'minor':
      return 'info-circle-fill';
    default:
      return 'info-circle';
  }
};
