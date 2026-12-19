import { HttpInterceptorFn } from '@angular/common/http';

/**
 * Adds the JWT returned by /auth/login to every API call.
 * The login component stores the whole login response under the "user" key.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  // localStorage does not exist during server-side rendering.
  if (typeof localStorage === 'undefined') {
    return next(req);
  }

  const token = readToken();
  return next(token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req);
};

function readToken(): string | null {
  try {
    const user = JSON.parse(localStorage.getItem('user') ?? 'null');
    return user?.token ?? localStorage.getItem('token');
  } catch {
    return null;
  }
}
