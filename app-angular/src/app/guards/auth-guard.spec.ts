import { ActivatedRouteSnapshot, Router, RouterStateSnapshot } from '@angular/router';
import { KeycloakService } from 'keycloak-angular';
import { describe, expect, it, vi } from 'vitest';
import { AuthGuard } from './auth-guard';

describe('AuthGuard', () => {
  function setup(authenticated: boolean, roles: string[] = []) {
    const login = vi.fn().mockResolvedValue(undefined);
    const keycloak = { login } as unknown as KeycloakService;
    const guard = new AuthGuard({} as Router, keycloak);
    Object.assign(guard, { authenticated, roles });
    return { guard, login };
  }

  const state = { url: '/products' } as RouterStateSnapshot;
  const route = (roles?: string[]) =>
    ({ data: { roles } }) as unknown as ActivatedRouteSnapshot;

  it('allows authenticated users when no role is required', async () => {
    const { guard, login } = setup(true);
    expect(await guard.isAccessAllowed(route(), state)).toBe(true);
    expect(login).not.toHaveBeenCalled();
  });

  it('allows users possessing all required roles', async () => {
    const { guard } = setup(true, ['ADMIN', 'USER']);
    expect(await guard.isAccessAllowed(route(['ADMIN', 'USER']), state)).toBe(true);
  });

  it('denies users missing a required role', async () => {
    const { guard } = setup(true, ['USER']);
    expect(await guard.isAccessAllowed(route(['ADMIN']), state)).toBe(false);
  });

  it('redirects unauthenticated users without allowing activation', async () => {
    const { guard, login } = setup(false);
    expect(await guard.isAccessAllowed(route(), state)).toBe(false);
    expect(login).toHaveBeenCalledWith({
      redirectUri: window.location.origin + state.url
    });
  });
});
