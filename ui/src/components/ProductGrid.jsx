import React from 'react';
import ProductCard from './ProductCard';
import '../css/styles.css';

export default function ProductGrid({ products }) {
    return (
        <div className="product-grid">
            {products.map(prod => (
                <ProductCard key={prod.id} product={prod} />
            ))}
        </div>
    );
}