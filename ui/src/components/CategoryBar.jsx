import React from 'react';
import { logStudyEvent } from '../utils/studyLog';

export default function CategoryBar({ categories = [], selected, onSelect }) {
    const handleClick = (cat) => {
        onSelect(cat);
        logStudyEvent({
            action: 'filter_change',
            target: '/products',
            metadata: { category: cat }
        });
    };

    return (
        <div className="category-bar">
            {categories.map(cat => (
                <button
                    key={cat}
                    className={`category-pill ${selected === cat ? 'selected' : ''}`}
                    onClick={() => handleClick(cat)}
                >
                    {cat}
                </button>
            ))}
        </div>
    );
}