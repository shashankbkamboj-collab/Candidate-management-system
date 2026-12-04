
import {
  Component,
  OnInit,
  ChangeDetectorRef
} from '@angular/core';

import { CommonModule } from '@angular/common';

import {
  FormBuilder,
  ReactiveFormsModule,
  Validators
} from '@angular/forms';

import {
  ActivatedRoute,
  Router
} from '@angular/router';

import { CandidateService } from '../../services/candidate.service';
import { Candidate } from '../../models/candidate.model';

@Component({
  selector: 'app-candidate-form',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './candidate-form.html',
  styleUrl: './candidate-form.css'
})
export class CandidateForm implements OnInit {

  isEditMode = false;
  candidateId!: number;

  isLoading = false;
  isSubmitting = false;

  errorMessage = '';
  successMessage = '';

  candidateForm;

  constructor(
    private fb: FormBuilder,
    private candidateService: CandidateService,
    private router: Router,
    private route: ActivatedRoute,
    private cdr: ChangeDetectorRef
  ) {

    this.candidateForm = this.fb.group({

      firstName: ['', [
        Validators.required,
        Validators.maxLength(50)
      ]],

      lastName: ['', [
        Validators.required,
        Validators.maxLength(50)
      ]],

      email: ['', [
        Validators.required,
        Validators.email,
        Validators.maxLength(150)
      ]],

      mobileNumber: ['', [
        Validators.required,
        Validators.pattern(/^[0-9]{10}$/)
      ]],

      dateOfBirth: [''],

      location: ['', [
        Validators.required,
        Validators.maxLength(100)
      ]],

      totalExperience: [0, [
        Validators.required,
        Validators.min(0),
        Validators.max(999.99)
      ]],

      currentCompany: [''],

      currentDesignation: [''],

      noticePeriod: [0, [
        Validators.required,
        Validators.min(0),
        Validators.max(365)
      ]],

      highestQualification: ['', Validators.required],

      skills: ['', Validators.required],

      status: ['APPLIED', Validators.required],

      resumeUrl: [''],

      recruiterNotes: ['']

    });

  }

  ngOnInit(): void {

    const id = this.route.snapshot.paramMap.get('id');

    if (id) {

      this.isEditMode = true;
      this.candidateId = Number(id);

      this.loadCandidate(this.candidateId);

    }

  }

  // Fetch existing candidate details
  loadCandidate(id: number): void {

    this.isLoading = true;
    this.errorMessage = '';

    this.candidateService.getCandidateById(id).subscribe({

      next: (candidate: Candidate) => {

        console.log('Candidate fetched successfully:', candidate);

        this.candidateForm.patchValue({

          firstName: candidate.firstName,
          lastName: candidate.lastName,
          email: candidate.email,
          mobileNumber: candidate.mobileNumber,
          dateOfBirth: candidate.dateOfBirth || '',
          location: candidate.location,
          totalExperience: candidate.totalExperience,
          currentCompany: candidate.currentCompany || '',
          currentDesignation: candidate.currentDesignation || '',
          noticePeriod: candidate.noticePeriod,
          highestQualification: candidate.highestQualification,
          skills: candidate.skills?.join(', ') || '',
          status: candidate.status,
          resumeUrl: candidate.resumeUrl || '',
          recruiterNotes: candidate.recruiterNotes || ''

        });

        this.isLoading = false;

        this.cdr.detectChanges();

      },

      error: (error) => {

        console.error('Error fetching candidate:', error);

        this.errorMessage =
          error.error?.message ||
          'Unable to load candidate details.';

        this.isLoading = false;

        this.cdr.detectChanges();

      }

    });

  }

  // Create or update candidate
  onSubmit(): void {

    if (this.candidateForm.invalid) {

      this.candidateForm.markAllAsTouched();

      return;

    }

    this.isSubmitting = true;
    this.errorMessage = '';

    const formValue = this.candidateForm.getRawValue();

    const candidate: Candidate = {

      firstName: String(formValue.firstName ?? '').trim(),

      lastName: String(formValue.lastName ?? '').trim(),

      email: String(formValue.email ?? '').trim(),

      mobileNumber: String(formValue.mobileNumber ?? '').trim(),

      dateOfBirth: formValue.dateOfBirth || undefined,

      location: String(formValue.location ?? '').trim(),

      totalExperience: Number(formValue.totalExperience),

      currentCompany: formValue.currentCompany || undefined,

      currentDesignation: formValue.currentDesignation || undefined,

      noticePeriod: Number(formValue.noticePeriod),

      highestQualification: String(
        formValue.highestQualification ?? ''
      ).trim(),

      skills: String(formValue.skills ?? '')
        .split(',')
        .map(skill => skill.trim())
        .filter(skill => skill.length > 0),

      status: String(formValue.status ?? 'APPLIED'),

      resumeUrl: formValue.resumeUrl || undefined,

      recruiterNotes: formValue.recruiterNotes || undefined

    };

    if (this.isEditMode) {

      this.updateCandidate(candidate);

    } else {

      this.createCandidate(candidate);

    }

  }

  // Create new candidate
  createCandidate(candidate: Candidate): void {

    this.candidateService.createCandidate(candidate).subscribe({

      next: () => {

        this.isSubmitting = false;

        this.router.navigate(['/candidates']);

      },

      error: (error) => {

        console.error('Error creating candidate:', error);

        this.errorMessage =
          error.error?.message ||
          'Unable to create candidate. Please try again.';

        this.isSubmitting = false;

        this.cdr.detectChanges();

      }

    });

  }

  // Update existing candidate
  updateCandidate(candidate: Candidate): void {

    this.candidateService
      .updateCandidate(this.candidateId, candidate)
      .subscribe({

        next: () => {

          this.isSubmitting = false;

          this.router.navigate(['/candidates']);

        },

        error: (error) => {

          console.error('Error updating candidate:', error);

          this.errorMessage =
            error.error?.message ||
            'Unable to update candidate. Please try again.';

          this.isSubmitting = false;

          this.cdr.detectChanges();

        }

      });

  }

  // Cancel and return to candidate list
  cancel(): void {

    this.router.navigate(['/candidates']);

  }

}
