
import React from 'react';
import '../css/styles.css';

export default function SortAndPriceBar({
                                            sort, onSort,
                                            minPrice, maxPrice, onMinPrice, onMaxPrice,
                                            onApply
                                        }) {
    return (
        <div className="sort-price-bar">
            <div className="sort-group">
                <label htmlFor="sort">Sort</label>
                <select id="sort" value={sort} onChange={e => onSort(e.target.value)}>
                    <option value="">Default</option>
                    <option value="newest">Newest</option>
                    <option value="oldest">Oldest</option>
                    <option value="price_asc">Price: Low → High</option>
                    <option value="price_desc">Price: High → Low</option>
                </select>
            </div>

            <div className="price-group">
                <label>Price</label>
                <input type="number" placeholder="Min" value={minPrice} onChange={e => onMinPrice(e.target.value)} />
                <span className="dash">—</span>
                <input type="number" placeholder="Max" value={maxPrice} onChange={e => onMaxPrice(e.target.value)} />
                <button className="apply" onClick={onApply}>Apply</button>
            </div>
        </div>
    );
}
