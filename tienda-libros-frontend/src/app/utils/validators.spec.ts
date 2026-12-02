import { FormControl } from '@angular/forms';
import { correoGmailValidator } from './validators';

const validar = (valor: string) => correoGmailValidator(new FormControl(valor));

describe('correoGmailValidator', () => {
  it('acepta un correo @gmail.com', () => {
    expect(validar('admin@gmail.com')).toBeNull();
    expect(validar('maria.lopez+libros@gmail.com')).toBeNull();
  });

  it('no valida el campo vacío (eso lo hace required)', () => {
    expect(validar('')).toBeNull();
  });

  it('exige el "@"', () => {
    expect(validar('admingmail.com')).toEqual({ sinArroba: true });
  });

  it('exige texto antes del "@"', () => {
    expect(validar('@gmail.com')).toEqual({ sinUsuario: true });
  });

  it('exige que el dominio sea gmail.com', () => {
    expect(validar('admin@hotmail.com')).toEqual({ dominio: true });
    expect(validar('admin@gmail')).toEqual({ dominio: true });
    expect(validar('admin@gmail.com.pe')).toEqual({ dominio: true });
  });

  it('rechaza caracteres no permitidos', () => {
    expect(validar('ad min@gmail.com')).toEqual({ formato: true });
  });
});
