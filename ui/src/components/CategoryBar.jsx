import React from 'react';
import '/src/css/styles.css';

export default function CategoryBar({ categories, selected, onSelect }) {
    return (
        <div className="category-bar">
            {categories.map(cat => (
                <button
                    key={cat}
                    onClick={() => onSelect(cat)}
                    className={
                        cat === selected ? 'category-pill selected' : 'category-pill'
                    }
                >
                    {cat}
                </button>
            ))}
        </div>
    );
}