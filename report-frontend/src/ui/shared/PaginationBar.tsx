import { ChevronLeft, ChevronRight } from "lucide-react";

export type PaginationBarProps = {
  page: number;
  totalPages: number;
  totalElements: number;
  pageSize: number;
  loading: boolean;
  onPageChange: (nextPage: number) => void;
  onPageSizeChange: (nextSize: number) => void;
};

const PAGE_SIZE_OPTIONS = [5, 10, 20];

export function PaginationBar({
  page,
  totalPages,
  totalElements,
  pageSize,
  loading,
  onPageChange,
  onPageSizeChange
}: PaginationBarProps) {
  if (totalElements === 0) {
    return null;
  }

  const from = totalElements === 0 ? 0 : page * pageSize + 1;
  const to = Math.min((page + 1) * pageSize, totalElements);
  const canPrev = page > 0 && !loading;
  const canNext = page < totalPages - 1 && !loading;

  return (
    <div className="pagination-bar">
      <div className="pagination-bar__info">
        <span className="pagination-bar__range">
          {from}–{to} из {totalElements}
        </span>
        <label className="pagination-bar__size">
          <span>На странице</span>
          <select
            value={pageSize}
            onChange={(event) => onPageSizeChange(Number(event.target.value))}
            disabled={loading}
          >
            {PAGE_SIZE_OPTIONS.map((n) => (
              <option key={n} value={n}>
                {n}
              </option>
            ))}
          </select>
        </label>
      </div>
      <div className="pagination-bar__nav">
        <button
          type="button"
          className="pagination-bar__btn"
          onClick={() => onPageChange(page - 1)}
          disabled={!canPrev}
          aria-label="Предыдущая страница"
        >
          <ChevronLeft size={18} />
        </button>
        <span className="pagination-bar__page">
          {totalPages === 0 ? 0 : page + 1} / {Math.max(totalPages, 1)}
        </span>
        <button
          type="button"
          className="pagination-bar__btn"
          onClick={() => onPageChange(page + 1)}
          disabled={!canNext}
          aria-label="Следующая страница"
        >
          <ChevronRight size={18} />
        </button>
      </div>
    </div>
  );
}
