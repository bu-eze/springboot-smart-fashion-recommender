import React from 'react';
import '/src/css/styles.css';

export default function ProductCard({ product }) {
    const { name, price, imageUrl, color, size } = product;

    return (
        <div className="product-card">
            <div className="product-image">
                {imageUrl ? (
                    <img src={imageUrl} alt={name} />
                ) : (
                    <div className="no-image">No Image</div>
                )}
            </div>
            <div className="product-info">
                <h2 className="product-name">{name || 'Unnamed Product'}</h2>
                <p className="product-attr">{color || ''} {size || ''}</p>
                <div className="product-price">£{price}</div>
            </div>
        </div>
    );
}