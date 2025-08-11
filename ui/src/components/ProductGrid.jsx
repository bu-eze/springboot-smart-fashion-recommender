import React from 'react';
import ProductCard from './ProductCard';
import '../css/styles.css';

export default function ProductGrid({ products, onClickImage }) {
    const columns = 6;
    const rows = Math.ceil(products.length / columns);
    const gap =  20;

    const gridStyle = {
        display:           'grid',
        gridTemplateColumns:`repeat(${columns}, 1fr)`,
        gridAutoRows:      `calc((100% - ${(rows - 1) * gap}px) / ${rows})`,
        gap:               `${gap}px`,
        margin:            '0 auto',
        width:             '100%',
    };

    return (
        <div className="product-grid"
             style={gridStyle}
        >
            {products.map(prod => (
                <ProductCard
                    key={prod.id}
                    product={prod}
                    onClickImage={onClickImage}
                />
            ))}
        </div>
    );
}