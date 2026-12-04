
import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Candidate } from '../models/candidate.model';

@Injectable({
  providedIn: 'root'
})
export class CandidateService {

  private apiUrl = 'http://localhost:8080/candidate/controller';

  constructor(private http: HttpClient) {}

  // Get all candidates
  getAllCandidates(): Observable<Candidate[]> {
    return this.http.get<Candidate[]>(
      `${this.apiUrl}/getAllCandidates`
    );
  }

  // Get candidates using server-side pagination
  getAllCandidatesPaginated(
    page: number = 0,
    size: number = 10
  ): Observable<any> {

    const params = new HttpParams()
      .set('page', page)
      .set('size', size);

    return this.http.get<any>(
      `${this.apiUrl}/getAllCandidatesPaginated`,
      { params }
    );
  }

  // Get candidate by ID
  getCandidateById(id: number): Observable<Candidate> {
    return this.http.get<Candidate>(
      `${this.apiUrl}/getCandidateById/${id}`
    );
  }

  // Create candidate
  createCandidate(candidate: Candidate): Observable<Candidate> {
    return this.http.post<Candidate>(
      `${this.apiUrl}/createCandidate`,
      candidate
    );
  }

  // Update candidate
  updateCandidate(id: number, candidate: Candidate): Observable<Candidate> {
    return this.http.put<Candidate>(
      `${this.apiUrl}/updateCandidate/${id}`,
      candidate
    );
  }

  // Delete candidate
  deleteCandidate(id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/deleteCandidate/${id}`
    );
  }

  // Search candidates with pagination
  searchCandidates(
    keyword: string,
    page: number = 0,
    size: number = 10
  ): Observable<any> {

    const params = new HttpParams()
      .set('keyword', keyword)
      .set('page', page)
      .set('size', size);

    return this.http.get<any>(
      `${this.apiUrl}/searchCandidates`,
      { params }
    );
  }

  // Filter candidates with pagination
  filterCandidates(
    location?: string,
    status?: string,
    page: number = 0,
    size: number = 10
  ): Observable<any> {

    let params = new HttpParams()
      .set('page', page)
      .set('size', size);

    if (location) {
      params = params.set('location', location);
    }

    if (status) {
      params = params.set('status', status);
    }

    return this.http.get<any>(
      `${this.apiUrl}/filterCandidates`,
      { params }
    );
  }

}
