
/**
 * AttributeBar renders a row of pill buttons for filtering by an attribute (e.g., color, size).
 * Props:
 * - label: string (title for this filter row)
 * - options: array of strings (possible values, including an empty string for "All")
 * - selected: string (currently selected value)
 * - onSelect: function (value: string) => void, called when a pill is clicked
 */
import React from 'react';
import { logStudyEvent } from '../utils/studyLog';

export default function AttributeBar({ label, options = [], selected, onSelect, field }) {
    const handle = (val) => {
        onSelect(val);
        logStudyEvent({
            action: 'filter_change',
            target: '/products',
            metadata: { [field]: val }
        });
    };

    return (
        <div className="attribute-bar">
            {options.map(opt => (
                <button
                    key={opt}
                    className={`attribute-pills ${selected === opt ? 'selected' : ''}`}
                    onClick={() => handle(opt)}
                >
                    {opt}
                </button>
            ))}
        </div>
    );
}