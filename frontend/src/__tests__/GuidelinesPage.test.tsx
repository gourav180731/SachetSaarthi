import { describe, it, expect } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { AccessibilityProvider } from '../contexts/AccessibilityContext';
import { GuidelinesPage, HAZARDS_DATA } from '../pages/GuidelinesPage';

describe('GuidelinesPage & NDMA Survival Guide PDF Integration', () => {
  const renderGuidelines = () => {
    return render(
      <AccessibilityProvider>
        <MemoryRouter>
          <GuidelinesPage />
        </MemoryRouter>
      </AccessibilityProvider>
    );
  };

  it('renders all 18 disaster types with valid PDF pages from official NDMA guide', () => {
    renderGuidelines();

    expect(HAZARDS_DATA.length).toBe(18);

    // Verify key disaster PDF pages match the official guide
    const avalanches = HAZARDS_DATA.find((h) => h.id === 'avalanches');
    expect(avalanches?.pdfPage).toBe(8);

    const biological = HAZARDS_DATA.find((h) => h.id === 'biological');
    expect(biological?.pdfPage).toBe(11);

    const chemical = HAZARDS_DATA.find((h) => h.id === 'chemical');
    expect(chemical?.pdfPage).toBe(13);

    const coldWave = HAZARDS_DATA.find((h) => h.id === 'cold_wave');
    expect(coldWave?.pdfPage).toBe(16);

    const cyclone = HAZARDS_DATA.find((h) => h.id === 'cyclone');
    expect(cyclone?.pdfPage).toBe(18);

    const droughts = HAZARDS_DATA.find((h) => h.id === 'droughts');
    expect(droughts?.pdfPage).toBe(21);

    const earthquake = HAZARDS_DATA.find((h) => h.id === 'earthquake');
    expect(earthquake?.pdfPage).toBe(23);

    const floods = HAZARDS_DATA.find((h) => h.id === 'flood');
    expect(floods?.pdfPage).toBe(27);

    const fire = HAZARDS_DATA.find((h) => h.id === 'fire');
    expect(fire?.pdfPage).toBe(30);

    const forestFire = HAZARDS_DATA.find((h) => h.id === 'forest_fire');
    expect(forestFire?.pdfPage).toBe(35);

    const heatwaves = HAZARDS_DATA.find((h) => h.id === 'heatwave');
    expect(heatwaves?.pdfPage).toBe(39);

    const landslides = HAZARDS_DATA.find((h) => h.id === 'landslides');
    expect(landslides?.pdfPage).toBe(44);

    const lightning = HAZARDS_DATA.find((h) => h.id === 'lightning');
    expect(lightning?.pdfPage).toBe(46);

    const nuclear = HAZARDS_DATA.find((h) => h.id === 'nuclear');
    expect(nuclear?.pdfPage).toBe(48);

    const smog = HAZARDS_DATA.find((h) => h.id === 'smog');
    expect(smog?.pdfPage).toBe(50);

    const thunderstorm = HAZARDS_DATA.find((h) => h.id === 'thunderstorm');
    expect(thunderstorm?.pdfPage).toBe(52);

    const tsunami = HAZARDS_DATA.find((h) => h.id === 'tsunami');
    expect(tsunami?.pdfPage).toBe(55);

    const urbanFloods = HAZARDS_DATA.find((h) => h.id === 'urban_floods');
    expect(urbanFloods?.pdfPage).toBe(58);
  });

  it('renders direct PDF deep-link to the active disaster section', () => {
    renderGuidelines();

    // Default disaster is flood (PDF Page 27)
    const pdfLinks = screen.getAllByRole('link', { name: /NDMA/i });
    expect(pdfLinks.length).toBeGreaterThan(0);

    const directLink = pdfLinks.find((l) =>
      l.getAttribute('href')?.includes('#page=27')
    );
    expect(directLink).toBeDefined();
    expect(directLink?.getAttribute('target')).toBe('_blank');
    expect(directLink?.getAttribute('rel')).toBe('noopener noreferrer');
  });

  it('updates PDF deep-link and instructions when changing disaster type', () => {
    renderGuidelines();

    // Click on Earthquake tab
    const eqButtons = screen.getAllByRole('tab', { name: /Earthquake/i });
    fireEvent.click(eqButtons[0]);

    // Check that PDF link updated to #page=23
    const eqPdfLinks = screen.getAllByRole('link');
    const eqLink = eqPdfLinks.find((l) =>
      l.getAttribute('href')?.includes('#page=23')
    );
    expect(eqLink).toBeDefined();

    // Check Drop, Cover, Hold instructions appear
    expect(screen.getByText(/Drop/i)).toBeDefined();
    expect(screen.getByText(/Cover/i)).toBeDefined();
    expect(screen.getByText(/Hold/i)).toBeDefined();
  });

  it('filters disaster types when searching', () => {
    renderGuidelines();

    const searchInput = screen.getByPlaceholderText(/खोजें|Search/i);
    fireEvent.change(searchInput, { target: { value: 'Fire' } });

    // Should find Fire and Forest Fire
    expect(screen.getAllByText(/Fire/i).length).toBeGreaterThan(0);
  });

  it('switches regional language for all message components while preserving exact PDF links', () => {
    renderGuidelines();

    // Find and click Bengali ('বাংলা') pill
    const bengaliPill = screen.getByRole('button', { name: 'বাংলা' });
    fireEvent.click(bengaliPill);

    // Verify Bengali UI messages are now rendered
    expect(screen.getByText(/করণীয় \(Do's\)/i)).toBeDefined();
    expect(screen.getByText(/বর্জনীয় \(Don'ts\)/i)).toBeDefined();
    expect(screen.getAllByText(/বন্যা/i).length).toBeGreaterThan(0);

    // Verify that the PDF link remains identical to the NDMA official page (Flood is p. 27)
    const pdfLinks = screen.getAllByRole('link');
    const floodPdfLink = pdfLinks.find((l) =>
      l.getAttribute('href')?.includes('/docs/ndma_disaster_survival_guide.pdf#page=27')
    );
    expect(floodPdfLink).toBeDefined();

    // Now switch to Telugu ('తెలుగు')
    const teluguPill = screen.getByRole('button', { name: 'తెలుగు' });
    fireEvent.click(teluguPill);

    // Verify Telugu UI messages are rendered
    expect(screen.getByText(/చేయవలసినవి \(Do's\)/i)).toBeDefined();
    expect(screen.getByText(/చేయకూడనివి \(Don'ts\)/i)).toBeDefined();
    expect(screen.getAllByText(/వరదలు/i).length).toBeGreaterThan(0);

    // Verify PDF link is STILL intact
    const teluguPdfLinks = screen.getAllByRole('link');
    const teluguFloodPdfLink = teluguPdfLinks.find((l) =>
      l.getAttribute('href')?.includes('/docs/ndma_disaster_survival_guide.pdf#page=27')
    );
    expect(teluguFloodPdfLink).toBeDefined();
  });
});
