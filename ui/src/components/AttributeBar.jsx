
/**
 * AttributeBar renders a row of pill buttons for filtering by an attribute (e.g., color, size).
 * Props:
 * - label: string (title for this filter row)
 * - options: array of strings (possible values, including an empty string for "All")
 * - selected: string (currently selected value)
 * - onSelect: function (value: string) => void, called when a pill is clicked
 */
export default function AttributeBar ({label, options, selected, onSelect}) {

    const selectedValue = typeof selected === 'string' ? selected : String(selected || 'All');

    return (
        <div className="attribute-bar">
            <div className="attribute-label">{label}</div>
            <div className="attribute-pills">
                {options.map(opt => {
                    const value = opt || 'All';
                    const valueStr = String(value);
                    const isSelected = valueStr.toLowerCase() === selectedValue.toLowerCase();

                    return (
                        <button
                            key={valueStr}
                            onClick={() => onSelect(opt || '')}
                            className={isSelected ? 'attribute-pill selected' : 'attribute-pill'}
                        >
                            {valueStr}
                        </button>
                    );
                })}
            </div>
        </div>
    );
}