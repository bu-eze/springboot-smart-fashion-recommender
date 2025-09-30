
import React from 'react';
import { logStudyEvent } from '../utils/studyLog';

export default function SortAndPriceBar({
                                            sort, onSort,
                                            minPrice, maxPrice, onMinPrice, onMaxPrice,
                                            onApply
                                        }) {

    const handleSort = (value) => {
        onSort(value);
        logStudyEvent({
            action: 'sort_change',
            target: '/products',
            metadata: { sort: value }
        });
    };

    const handleApply = () => {
        onApply?.();
        logStudyEvent({
            action: 'price_apply',
            target: '/products',
            metadata: {
                minPrice: (minPrice === '' ? null : minPrice),
                maxPrice: (maxPrice === '' ? null : maxPrice)
            }
        });
    };

    return (
        <div className="sort-price-bar">
            <div className="sort-group">
                <label htmlFor="sort">Sort</label>
                <select id="sort" value={sort} onChange={e => handleSort(e.target.value)}>
                    <option value="">Default</option>
                    <option value="relevance">Relevance</option>
                    <option value="newest">Newest</option>
                    <option value="oldest">Oldest</option>
                    <option value="price_asc">Price: Low to High</option>
                    <option value="price_desc">Price: High to Low</option>
                    <option value="popularity">Popularity</option>
                </select>
            </div>

            <div className="price-group">
                <label>Price</label>
                <input type="number" placeholder="Min" value={minPrice} onChange={e => onMinPrice(e.target.value)} />
                <span className="dash">—</span>
                <input type="number" placeholder="Max" value={maxPrice} onChange={e => onMaxPrice(e.target.value)} />
                <button className="apply" onClick={handleApply}>Apply</button>
            </div>
        </div>
    );
}
