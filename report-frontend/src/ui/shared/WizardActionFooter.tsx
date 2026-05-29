import type { ReactNode } from "react";

type WizardActionFooterProps = {
  error?: string | null;
  children: ReactNode;
  split?: boolean;
};

export function WizardActionFooter({ error, children, split }: WizardActionFooterProps) {
  return (
    <div className={`wizard-action-footer ${split ? "wizard-action-footer--split" : ""}`}>
      {error && (
        <p className="wizard-form-error" role="alert">
          {error}
        </p>
      )}
      {children}
    </div>
  );
}
