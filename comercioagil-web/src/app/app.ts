import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Confirmacao } from './shared/components/confirmacao/confirmacao';
import { Toast } from './shared/components/toast/toast';

@Component({
  imports: [Confirmacao, RouterOutlet, Toast],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {}
