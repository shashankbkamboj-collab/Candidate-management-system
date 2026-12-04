
import {
  Component,
  OnInit,
  ChangeDetectorRef
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { finalize, Observable } from 'rxjs';

import { CandidateService } from '../../services/candidate.service';
import { Candidate } from '../../models/candidate.model';

@Component({
  selector: 'app-candidate-list',
  imports: [CommonModule],
  templateUrl: './candidate-list.html',
  styleUrl: './candidate-list.css'
})
export class CandidateList implements OnInit {

  candidates: Candidate[] = [];

  isLoading = false;
  isDeleting = false;

  deletingCandidateId: number | null = null;
  candidateToDelete: Candidate | null = null;

  errorMessage = '';
  successMessage = '';

  // Search and filter values
  keyword = '';
  selectedStatus = '';
  selectedLocation = '';

  locations: string[] = [];

  // Pagination values
  currentPage = 0;
  pageSize = 5;
  totalElements = 0;
  totalPages = 0;

  constructor(
    private candidateService: CandidateService,
    private cdr: ChangeDetectorRef,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadLocations();
    this.loadCandidates();
  }

  // Load locations for the dropdown
  loadLocations(): void {

    this.candidateService.getAllCandidates().subscribe({

      next: (data: Candidate[]) => {

        this.locations = [
          ...new Set(
            data
              .map(candidate => candidate.location)
              .filter(location => !!location)
          )
        ].sort();

      },

      error: (error) => {
        console.error('Unable to load candidate locations:', error);
      }

    });

  }

  // Extract records from Spring Boot Page response
  private extractCandidates(response: any): Candidate[] {

    if (Array.isArray(response)) {
      return response;
    }

    return response?.content || [];

  }

  // Update pagination information
  private updatePagination(response: any): void {

    if (Array.isArray(response)) {

      this.totalElements = response.length;
      this.totalPages = Math.ceil(response.length / this.pageSize);
      this.currentPage = 0;

      return;

    }

    this.totalElements = response?.totalElements ?? 0;
    this.totalPages = response?.totalPages ?? 0;
    this.currentPage = response?.number ?? this.currentPage;

  }

  // Fetch candidates for the current page
  loadCandidates(): void {

    this.isLoading = true;
    this.errorMessage = '';

    let request$: Observable<any>;

    const searchKeyword = this.keyword.trim();

    if (searchKeyword) {

      request$ = this.candidateService.searchCandidates(
        searchKeyword,
        this.currentPage,
        this.pageSize
      );

    } else if (this.selectedStatus || this.selectedLocation) {

      request$ = this.candidateService.filterCandidates(
        this.selectedLocation || undefined,
        this.selectedStatus || undefined,
        this.currentPage,
        this.pageSize
      );

    } else {

      request$ = this.candidateService.getAllCandidatesPaginated(
        this.currentPage,
        this.pageSize
      );

    }

    request$
      .pipe(
        finalize(() => {
          this.isLoading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({

        next: (response: any) => {

          this.candidates = this.extractCandidates(response);
          this.updatePagination(response);

        },

        error: (error) => {

          console.error('Error loading candidates:', error);

          this.errorMessage =
            error.error?.message ||
            'Unable to load candidates. Please check the backend API.';

          this.candidates = [];

        }

      });

  }

  // Search and apply filters
  applyFilters(): void {

    this.currentPage = 0;
    this.successMessage = '';

    this.loadCandidates();

  }

  // Reset search and filters
  resetFilters(): void {

    this.keyword = '';
    this.selectedStatus = '';
    this.selectedLocation = '';

    this.currentPage = 0;

    this.successMessage = '';

    this.loadCandidates();

  }

  // Navigate to a specific page
  goToPage(page: number): void {

    if (
      page < 0 ||
      page >= this.totalPages ||
      page === this.currentPage ||
      this.isLoading
    ) {
      return;
    }

    this.currentPage = page;

    this.loadCandidates();

  }

  // Previous page
  previousPage(): void {

    if (this.currentPage > 0) {
      this.goToPage(this.currentPage - 1);
    }

  }

  // Next page
  nextPage(): void {

    if (this.currentPage < this.totalPages - 1) {
      this.goToPage(this.currentPage + 1);
    }

  }

  // Change number of records per page
  changePageSize(event: Event): void {

    const value = (event.target as HTMLSelectElement).value;

    this.pageSize = Number(value);
    this.currentPage = 0;

    this.loadCandidates();

  }

  // Calculate first displayed record number
  get startRecord(): number {

    if (this.totalElements === 0) {
      return 0;
    }

    return this.currentPage * this.pageSize + 1;

  }

  // Calculate last displayed record number
  get endRecord(): number {

    return Math.min(
      (this.currentPage + 1) * this.pageSize,
      this.totalElements
    );

  }

  // Generate page numbers
  get pageNumbers(): number[] {

    return Array.from(
      { length: this.totalPages },
      (_, index) => index
    );

  }

  // Navigate to Add Candidate form
  addCandidate(): void {
    this.router.navigate(['/candidates/add']);
  }

  // Navigate to Edit Candidate form
  editCandidate(id: number): void {
    this.router.navigate(['/candidates/edit', id]);
  }

  // Navigate to Candidate Details page
  viewCandidate(id: number): void {
    this.router.navigate(['/candidates/view', id]);
  }

  // Open delete confirmation dialog
  confirmDelete(candidate: Candidate): void {
    this.candidateToDelete = candidate;
    this.errorMessage = '';
  }

  // Close delete confirmation dialog
  cancelDelete(): void {

    if (this.isDeleting) {
      return;
    }

    this.candidateToDelete = null;

  }

  // Delete selected candidate
  deleteCandidate(): void {

    if (
      !this.candidateToDelete ||
      this.candidateToDelete.id == null ||
      this.isDeleting
    ) {
      return;
    }

    const id = this.candidateToDelete.id;

    this.isDeleting = true;
    this.deletingCandidateId = id;

    this.errorMessage = '';
    this.successMessage = '';

    this.candidateService.deleteCandidate(id)
      .pipe(
        finalize(() => {
          this.isDeleting = false;
          this.deletingCandidateId = null;
          this.cdr.detectChanges();
        })
      )
      .subscribe({

        next: () => {

          this.candidateToDelete = null;

          this.successMessage =
            'Candidate deleted successfully.';

          // Reload current page after deletion
          if (this.candidates.length === 1 && this.currentPage > 0) {
            this.currentPage--;
          }

          this.loadCandidates();

        },

        error: (error) => {

          console.error('Error deleting candidate:', error);

          this.errorMessage =
            error.error?.message ||
            'Unable to delete candidate. Please try again.';

          this.candidateToDelete = null;

        }

      });

  }

}
