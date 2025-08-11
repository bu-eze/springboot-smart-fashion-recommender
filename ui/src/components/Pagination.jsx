
import React from 'react';

export default function Pagination({ page, totalPages, onPrev, onNext, setPage }) {
    if (!totalPages || totalPages <= 1) return null;

    // build an array of page numbers to display:
    const delta = 1;              // how many pages to show on each side of current
    const range = [];
    for (let i = Math.max(0, page - delta); i <= Math.min(totalPages - 1, page + delta); i++) {
        range.push(i);
    }

    const pages = [];
    // always show first
    if (range[0] > 0) {
        pages.push(0);
        if (range[0] > 1) pages.push('start-ellipsis');
    }

    // then the “window”
    pages.push(...range);

    // always show last
    if (range[range.length - 1] < totalPages - 1) {
        if (range[range.length - 1] < totalPages - 2) pages.push('end-ellipsis');
        pages.push(totalPages - 1);
    }

    return (
        <div className="pagination">
            <button onClick={onPrev} disabled={page === 0} aria-label="Previous">
                ‹ Previous
            </button>

            {pages.map((p, idx) => {
                if (p === 'start-ellipsis' || p === 'end-ellipsis') {
                    return (
                        <span key={p + idx} className="ellipsis">
              …
            </span>
                    );
                }
                return (
                    <button
                        key={p}
                        className={`page-btn${p === page ? ' active' : ''}`}
                        onClick={() => setPage(p)}
                    >
                        {p + 1}
                    </button>
                );
            })}

            <button
                onClick={onNext}
                disabled={page + 1 >= totalPages}
                aria-label="Next"
            >
                Next ›
            </button>
        </div>
    );
}
