import { AbstractControl, ValidationErrors } from '@angular/forms';

/**
 * El usuario debe ser un correo de Gmail: necesita "@" y terminar en "gmail.com".
 * Devuelve un error distinto según lo que falte, para mostrar un mensaje claro:
 *   - sinArroba:    no tiene "@"
 *   - sinUsuario:   nada antes del "@"
 *   - dominio:      el dominio no es gmail.com
 *   - formato:      caracteres no permitidos o espacios
 * (si el campo está vacío no valida: de eso se encarga Validators.required)
 */
export function correoGmailValidator(control: AbstractControl): ValidationErrors | null {
  const valor = String(control.value ?? '').trim();
  if (!valor) return null;

  if (!valor.includes('@')) return { sinArroba: true };

  const [local, ...resto] = valor.split('@');
  const dominio = resto.join('@');

  if (!local) return { sinUsuario: true };
  if (dominio.toLowerCase() !== 'gmail.com') return { dominio: true };
  if (!/^[A-Za-z0-9._%+-]+$/.test(local)) return { formato: true };

  return null;
}
