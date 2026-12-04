
import { Routes } from '@angular/router';

import { Dashboard } from './components/dashboard/dashboard';

import { CandidateList } from './components/candidate-list/candidate-list';
import { CandidateForm } from './components/candidate-form/candidate-form';
import { CandidateDetails } from './components/candidate-details/candidate-details';

export const routes: Routes = [

  { path: 'dashboard', component: Dashboard },

  { path: 'candidates/add', component: CandidateForm },

  { path: 'candidates/edit/:id', component: CandidateForm },

  { path: 'candidates/view/:id', component: CandidateDetails },

  { path: 'candidates', component: CandidateList },

  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },

  { path: '**', redirectTo: 'dashboard' }

];
