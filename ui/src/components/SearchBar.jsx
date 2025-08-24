/*
import React, { useState } from 'react';

function SearchBar() {
    const [query, setQuery] = useState('');
    const items = [
        'Smartphone',
        'Laptop',
        'Headphones',
        'Smartwatch',
        'Tablet',
        'Camera',
        'Keyboard',
        'Mouse',
        'Charger',
        'Speakers',
    ];

    const filteredItems = items.filter((item) =>
        item.toLowerCase().includes(query.toLowerCase())
    );

    return (
        <div style={{ width: '300px', margin: '20px auto' }}>
            <input
                type="text"
                placeholder="Search fruits..."
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                style={{
                    width: '100%',
                    padding: '8px',
                    fontSize: '16px',
                    boxSizing: 'border-box',
                }}
            />

            {/!* Show suggestions if query exists *!/}
            {query && (
                <ul style={{
                    listStyle: 'none',
                    padding: 0,
                    marginTop: '8px',
                    border: '1px solid #ccc',
                    borderRadius: '4px',
                    maxHeight: '150px',
                    overflowY: 'auto',
                    backgroundColor: 'white',
                }}>
                    {filteredItems.length > 0 ? (
                        filteredItems.map((item, index) => (
                            <li key={index} style={{ padding: '8px', borderBottom: '1px solid #eee' }}>
                                {item}
                            </li>
                        ))
                    ) : (
                        <li style={{ padding: '8px' }}>No results found.</li>
                    )}
                </ul>
            )}
        </div>
    );
}

export default SearchBar;
*/


import React from 'react';

export default function SearchBar({ value, onChange }) {
    return (
        <div className="search-bar">
            <input
                value={value}
                onChange={(e) => onChange(e.target.value)}
                placeholder="Search by name, category, colour…"
                aria-label="Search products"
            />
        </div>
    );
}
