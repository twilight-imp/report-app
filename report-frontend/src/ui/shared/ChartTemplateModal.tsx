import { useEffect, type FormEvent, type ReactNode } from "react";
import { createPortal } from "react-dom";
import { X } from "lucide-react";

type ChartTemplateModalProps = {
  open: boolean;
  loading: boolean;
  title: string;
  subtitle: string;
  submitLabel: string;
  formError?: string | null;
  onClose: () => void;
  onSubmit: (event: FormEvent) => void;
  children: ReactNode;
};

export function ChartTemplateModal({
  open,
  loading,
  title,
  subtitle,
  submitLabel,
  formError,
  onClose,
  onSubmit,
  children
}: ChartTemplateModalProps) {
  useEffect(() => {
    if (!open) {
      return;
    }
    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === "Escape") {
        onClose();
      }
    };
    document.addEventListener("keydown", onKeyDown);
    const previousOverflow = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    return () => {
      document.removeEventListener("keydown", onKeyDown);
      document.body.style.overflow = previousOverflow;
    };
  }, [open, onClose]);

  if (!open) {
    return null;
  }

  return createPortal(
    <div
      className="modal-overlay"
      role="presentation"
      onClick={() => {
        if (!loading) {
          onClose();
        }
      }}
    >
      <div
        className="modal-sheet"
        role="dialog"
        aria-modal="true"
        aria-labelledby="chart-template-modal-title"
        onClick={(event) => event.stopPropagation()}
      >
        <header className="modal-sheet__header">
          <div>
            <h2 id="chart-template-modal-title" className="modal-sheet__title">
              {title}
            </h2>
            <p className="modal-sheet__subtitle">{subtitle}</p>
          </div>
          <button
            type="button"
            className="modal-sheet__close icon-plain"
            aria-label="Закрыть"
            disabled={loading}
            onClick={onClose}
          >
            <X size={18} aria-hidden />
          </button>
        </header>

        <form onSubmit={onSubmit} className="form template-form template-form--wizard modal-sheet__body">
          {children}
          {formError && <p className="error modal-sheet__error">{formError}</p>}
          <div className="modal-sheet__footer modal-sheet__footer--single">
            <button type="submit" className="btn btn--primary" disabled={loading}>
              {submitLabel}
            </button>
          </div>
        </form>
      </div>
    </div>,
    document.body
  );
}
