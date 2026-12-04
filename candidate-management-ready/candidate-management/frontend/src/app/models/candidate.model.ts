
export interface Candidate {

  id?: number;

  firstName: string;
  lastName: string;
  email: string;
  mobileNumber: string;

  dateOfBirth?: string;
  location: string;

  totalExperience: number;

  currentCompany?: string;
  currentDesignation?: string;

  noticePeriod: number;
  highestQualification: string;

  skills: string[];

  status: string;

  resumeUrl?: string;
  recruiterNotes?: string;

  createdAt?: string;
  updatedAt?: string;
}
