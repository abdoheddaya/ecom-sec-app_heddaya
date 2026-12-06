import { CommonModule } from '@angular/common';
import { TestBed } from '@angular/core/testing';
import { RouterModule } from '@angular/router';
import { KeycloakService } from 'keycloak-angular';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { App } from './app';

describe('App', () => {
  const keycloak = {
    isLoggedIn: vi.fn(),
    getUserRoles: vi.fn(),
    loadUserProfile: vi.fn(),
    login: vi.fn(),
    logout: vi.fn()
  };

  beforeEach(async () => {
    vi.resetAllMocks();
    keycloak.isLoggedIn.mockReturnValue(false);
    keycloak.getUserRoles.mockReturnValue([]);
    await TestBed.configureTestingModule({
      imports: [CommonModule, RouterModule.forRoot([])],
      declarations: [App],
      providers: [{ provide: KeycloakService, useValue: keycloak }]
    }).compileComponents();
  });

  it('renders navigation and login for anonymous users', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await fixture.whenStable();
    const element = fixture.nativeElement as HTMLElement;
    expect(element.textContent).toContain('Login');
    expect(element.querySelector('a[routerLink="/products"]')).toBeNull();
  });

  it('renders the profile and product link for administrators', async () => {
    keycloak.isLoggedIn.mockReturnValue(true);
    keycloak.getUserRoles.mockReturnValue(['ADMIN']);
    keycloak.loadUserProfile.mockResolvedValue({ username: 'demo-admin' });
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
    const element = fixture.nativeElement as HTMLElement;
    expect(element.textContent).toContain('demo-admin');
    expect(element.querySelector('a[routerLink="/products"]')).not.toBeNull();
  });
});
