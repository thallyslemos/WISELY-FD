"use client";

interface OwlLogoProps {
  className?: string;
  size?: number;
}

export function OwlLogo({ className = "", size = 40 }: OwlLogoProps) {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 100 100"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      className={className}
    >
      {/* Books stack */}
      <rect x="20" y="70" width="60" height="8" rx="1" stroke="currentColor" strokeWidth="2" fill="none" />
      <rect x="25" y="60" width="50" height="8" rx="1" stroke="currentColor" strokeWidth="2" fill="none" />
      <rect x="22" y="50" width="56" height="8" rx="1" stroke="currentColor" strokeWidth="2" fill="none" />
      
      {/* Book lines */}
      <line x1="28" y1="74" x2="72" y2="74" stroke="currentColor" strokeWidth="1" />
      <line x1="32" y1="64" x2="68" y2="64" stroke="currentColor" strokeWidth="1" />
      <line x1="30" y1="54" x2="70" y2="54" stroke="currentColor" strokeWidth="1" />
      
      {/* Owl body */}
      <ellipse cx="50" cy="32" rx="18" ry="22" stroke="currentColor" strokeWidth="2" fill="none" />
      
      {/* Owl ears */}
      <path d="M35 18 L32 10 L40 15" stroke="currentColor" strokeWidth="2" fill="none" strokeLinejoin="round" />
      <path d="M65 18 L68 10 L60 15" stroke="currentColor" strokeWidth="2" fill="none" strokeLinejoin="round" />
      
      {/* Owl eyes - large circles */}
      <circle cx="43" cy="28" r="8" stroke="currentColor" strokeWidth="2" fill="none" />
      <circle cx="57" cy="28" r="8" stroke="currentColor" strokeWidth="2" fill="none" />
      
      {/* Pupils */}
      <circle cx="43" cy="28" r="3" fill="currentColor" />
      <circle cx="57" cy="28" r="3" fill="currentColor" />
      
      {/* Eye highlights */}
      <circle cx="45" cy="26" r="1.5" fill="white" />
      <circle cx="59" cy="26" r="1.5" fill="white" />
      
      {/* Beak */}
      <path d="M50 34 L46 40 L50 38 L54 40 Z" stroke="currentColor" strokeWidth="1.5" fill="none" strokeLinejoin="round" />
      
      {/* Belly feathers */}
      <path d="M42 45 Q45 48 48 45" stroke="currentColor" strokeWidth="1.5" fill="none" strokeLinecap="round" />
      <path d="M52 45 Q55 48 58 45" stroke="currentColor" strokeWidth="1.5" fill="none" strokeLinecap="round" />
      <path d="M44 50 Q50 53 56 50" stroke="currentColor" strokeWidth="1.5" fill="none" strokeLinecap="round" />
      
      {/* Wings */}
      <path d="M32 35 Q28 42 32 48" stroke="currentColor" strokeWidth="2" fill="none" strokeLinecap="round" />
      <path d="M68 35 Q72 42 68 48" stroke="currentColor" strokeWidth="2" fill="none" strokeLinecap="round" />
      
      {/* Feet */}
      <path d="M42 52 L40 58" stroke="currentColor" strokeWidth="2" strokeLinecap="round" />
      <path d="M46 52 L46 58" stroke="currentColor" strokeWidth="2" strokeLinecap="round" />
      <path d="M54 52 L54 58" stroke="currentColor" strokeWidth="2" strokeLinecap="round" />
      <path d="M58 52 L60 58" stroke="currentColor" strokeWidth="2" strokeLinecap="round" />
    </svg>
  );
}

export default OwlLogo;
