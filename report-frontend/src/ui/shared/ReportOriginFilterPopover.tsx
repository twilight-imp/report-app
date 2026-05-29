import { Filter } from "lucide-react";
import { useEffect, useRef, useState } from "react";
import type { ReportOriginFilter } from "../../infrastructure/api";

const OPTIONS: { value: ReportOriginFilter; label: string }[] = [
  { value: "all", label: "Все отчёты" },
  { value: "manual", label: "Ручные" },
  { value: "scheduled", label: "Автоматические" }
];

type ReportOriginFilterPopoverProps = {
  value: ReportOriginFilter;
  disabled?: boolean;
  onChange: (value: ReportOriginFilter) => void;
};

export function ReportOriginFilterPopover({
  value,
  disabled,
  onChange
}: ReportOriginFilterPopoverProps) {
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

  const active = value !== "all";

  return (
    <div className="toolbar-popover" ref={rootRef}>
      <button
        type="button"
        className={`icon-plain${active ? " icon-plain--active" : ""}`}
        title="Фильтр по источнику"
        aria-label="Фильтр по источнику"
        aria-expanded={open}
        aria-haspopup="menu"
        disabled={disabled}
        onClick={() => setOpen((prev) => !prev)}
      >
        <Filter size={18} aria-hidden />
      </button>
      {open && (
        <menu className="toolbar-popover__menu" aria-label="Источник отчётов">
          {OPTIONS.map((option) => (
            <li key={option.value} role="none">
              <button
                type="button"
                role="menuitemradio"
                aria-checked={value === option.value}
                className={`toolbar-popover__item${
                  value === option.value ? " toolbar-popover__item--active" : ""
                }`}
                onClick={() => {
                  onChange(option.value);
                  setOpen(false);
                }}
              >
                {option.label}
              </button>
            </li>
          ))}
        </menu>
      )}
    </div>
  );
}
