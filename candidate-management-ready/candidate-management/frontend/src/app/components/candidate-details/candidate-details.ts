
import {
  Component,
  OnInit,
  ChangeDetectorRef
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';

import { CandidateService } from '../../services/candidate.service';
import { Candidate } from '../../models/candidate.model';

@Component({
  selector: 'app-candidate-details',
  imports: [CommonModule],
  templateUrl: './candidate-details.html',
  styleUrl: './candidate-details.css'
})
export class CandidateDetails implements OnInit {

  candidate: Candidate | null = null;

  candidateId!: number;

  isLoading = false;
  errorMessage = '';

  constructor(
    private candidateService: CandidateService,
    private route: ActivatedRoute,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {

    const id = this.route.snapshot.paramMap.get('id');

    if (!id || !Number.isInteger(Number(id)) || Number(id) <= 0) {
      this.errorMessage = 'Invalid candidate ID.';
      return;
    }

    this.candidateId = Number(id);

    this.loadCandidate();

  }

  // Fetch candidate details from Spring Boot
  loadCandidate(): void {

    this.isLoading = true;
    this.errorMessage = '';

    this.candidateService
      .getCandidateById(this.candidateId)
      .subscribe({

        next: (data: Candidate) => {

          this.candidate = data;

          console.log('Candidate details loaded:', data);

          this.isLoading = false;

          this.cdr.detectChanges();

        },

        error: (error) => {

          console.error('Error loading candidate details:', error);

          this.errorMessage =
            error.error?.message ||
            'Unable to load candidate details.';

          this.isLoading = false;

          this.cdr.detectChanges();

        }

      });

  }

  // Navigate to Edit Candidate page
  editCandidate(): void {

    this.router.navigate([
      '/candidates/edit',
      this.candidateId
    ]);

  }

  // Return to candidate list
  goBack(): void {

    this.router.navigate(['/candidates']);

  }

}
