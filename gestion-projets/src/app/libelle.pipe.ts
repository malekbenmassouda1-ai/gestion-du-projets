import { Pipe, PipeTransform } from '@angular/core';
import { LIBELLE } from './models';

/** {{ 'EN_COURS' | libelle }} → « En cours » */
@Pipe({ name: 'libelle', standalone: true })
export class LibellePipe implements PipeTransform {
  transform(valeur: string | null | undefined): string { return valeur ? (LIBELLE[valeur] ?? valeur) : '—'; }
}
