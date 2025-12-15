import React from 'react';
import { render } from '@testing-library/react';
import * as UIComponents from '../../components/ui';

describe('UI Components', () => {
  test('exports all components', () => {
    expect(UIComponents).toHaveProperty('ActivityTimeline');
    expect(UIComponents).toHaveProperty('Avatar');
    expect(UIComponents).toHaveProperty('Button');
    expect(UIComponents).toHaveProperty('Card');
    expect(UIComponents).toHaveProperty('ConfirmDialog');
    expect(UIComponents).toHaveProperty('Loader');
    expect(UIComponents).toHaveProperty('Modal');
    expect(UIComponents).toHaveProperty('NotificationBell');
    expect(UIComponents).toHaveProperty('Pagination');
    expect(UIComponents).toHaveProperty('SearchBar');
    expect(UIComponents).toHaveProperty('ThemeSwitcher');
  });

  test('components render without crashing', () => {
    // Test rendering a few key components
    const { ActivityTimeline, Avatar, Button } = UIComponents;
    
    const { container: container1 } = render(<ActivityTimeline />);
    expect(container1).toBeInTheDocument();
    
    const { container: container2 } = render(<Avatar name="Test User" />);
    expect(container2).toBeInTheDocument();
    
    const { container: container3 } = render(<Button>Test Button</Button>);
    expect(container3).toBeInTheDocument();
  });
});