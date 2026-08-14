import React from 'react';

interface CardProps extends React.HTMLAttributes<HTMLDivElement> {
  hoverable?: boolean;
  glass?: boolean;
  children: React.ReactNode;
}

export const Card: React.FC<CardProps> = ({
  hoverable = false,
  glass = true,
  className = '',
  children,
  ...props
}) => {
  return (
    <div
      className={`rounded-2xl p-6 transition-all duration-200 ${
        glass ? 'glass-card' : 'bg-slate-900 border border-slate-800'
      } ${hoverable ? 'glass-card-hover cursor-pointer' : ''} ${className}`}
      {...props}
    >
      {children}
    </div>
  );
};
