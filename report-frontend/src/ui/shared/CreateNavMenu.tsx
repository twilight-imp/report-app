import { ChevronDown, FileText, Repeat } from "lucide-react";
import { useEffect, useRef, useState } from "react";

type CreateNavMenuProps = {
  active: boolean;
  onNewReport: () => void;
  onNewSchedule: () => void;
};

export function CreateNavMenu({ active, onNewReport, onNewSchedule }: CreateNavMenuProps) {
  const [open, setOpen] = useState(false);
  const rootRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    function handleClickOutside(event: MouseEvent) {
      if (rootRef.current && !rootRef.current.contains(event.target as Node)) {
        setOpen(false);
      }
    }
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  return (
    <div className="create-nav" ref={rootRef}>
      <button
        type="button"
        className={`app-hero__nav-btn app-hero__nav-btn--cta${active ? " app-hero__nav-btn--active" : ""}`}
        aria-expanded={open}
        aria-haspopup="menu"
        onClick={() => setOpen((value) => !value)}
      >
        Создать
        <ChevronDown size={16} strokeWidth={1.9} aria-hidden />
      </button>
      {open && (
        <menu className="create-nav__menu">
          <button
            type="button"
            className="create-nav__item"
            onClick={() => {
              setOpen(false);
              onNewReport();
            }}
          >
            <FileText size={16} aria-hidden />
            Новый отчёт
          </button>
          <button
            type="button"
            className="create-nav__item"
            onClick={() => {
              setOpen(false);
              onNewSchedule();
            }}
          >
            <Repeat size={16} aria-hidden />
            Периодический шаблон
          </button>
        </menu>
      )}
    </div>
  );
}
