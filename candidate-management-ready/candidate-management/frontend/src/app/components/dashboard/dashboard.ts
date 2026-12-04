
import {
  Component,
  OnInit,
  ChangeDetectorRef
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';

import { CandidateService } from '../../services/candidate.service';
import { Candidate } from '../../models/candidate.model';

@Component({
  selector: 'app-dashboard',
  imports: [CommonModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {

  candidates: Candidate[] = [];

  isLoading = false;
  errorMessage = '';

  totalCandidates = 0;
  appliedCandidates = 0;
  screeningCandidates = 0;
  shortlistedCandidates = 0;
  interviewCandidates = 0;
  selectedCandidates = 0;
  rejectedCandidates = 0;

  constructor(
    private candidateService: CandidateService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadDashboardData();
  }

  // Fetch candidates and calculate dashboard statistics
  loadDashboardData(): void {

    this.isLoading = true;
    this.errorMessage = '';

    this.candidateService.getAllCandidates()
      .pipe(
        finalize(() => {
          this.isLoading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({

        next: (data: Candidate[]) => {

          this.candidates = data;

          this.calculateStatistics();

        },

        error: (error) => {

          console.error('Dashboard data loading failed:', error);

          this.errorMessage =
            'Unable to load dashboard data. Please check the backend connection.';

        }

      });

  }

  // Calculate candidate counts by status
  calculateStatistics(): void {

    this.totalCandidates = this.candidates.length;

    this.appliedCandidates = this.countByStatus('APPLIED');

    this.screeningCandidates = this.countByStatus('SCREENING');

    this.shortlistedCandidates = this.countByStatus('SHORTLISTED');

    this.interviewCandidates = this.countByStatus('INTERVIEW');

    this.selectedCandidates = this.countByStatus('SELECTED');

    this.rejectedCandidates = this.countByStatus('REJECTED');

  }

  // Count candidates belonging to a particular status
  private countByStatus(status: string): number {

    return this.candidates.filter(
      candidate => candidate.status === status
    ).length;

  }

  // Calculate percentage for status distribution
  getPercentage(count: number): number {

    if (this.totalCandidates === 0) {
      return 0;
    }

    return Math.round(
      (count / this.totalCandidates) * 100
    );

  }

  // Return recently added candidates
  get recentCandidates(): Candidate[] {

    return [...this.candidates]
      .sort((a, b) => {

        const dateA = a.createdAt
          ? new Date(a.createdAt).getTime()
          : 0;

        const dateB = b.createdAt
          ? new Date(b.createdAt).getTime()
          : 0;

        return dateB - dateA;

      })
      .slice(0, 5);

  }

  // Navigate to candidate list
  viewAllCandidates(): void {
    this.router.navigate(['/candidates']);
  }

  // Navigate to Add Candidate
  addCandidate(): void {
    this.router.navigate(['/candidates/add']);
  }

  // Open candidate details
  viewCandidate(id: number): void {
    this.router.navigate(['/candidates/view', id]);
  }

}
