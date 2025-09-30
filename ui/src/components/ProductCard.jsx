
import React from 'react';
// import '../css/styles.css';
import { useNavigate } from "react-router-dom";

export default function ProductCard({ product }) {
    const navigate = useNavigate();

    const { productDisplayName, baseColor, size, price } = product;

    const thumbnailSrc = product.thumbnailUrl
        ? `${product.thumbnailUrl}`
        : '/images/no-image.png';

    const pop = Number.isFinite(Number(product?.popularityScore))
        ? Math.round(Number(product.popularityScore))
        : null;

    const goToDetails = () => {
        if (!product?.id) return;
        // track click
        fetch(`http://localhost:8080/products/${product.id}/event?type=click`, {
            method: 'POST'
        }).catch(() => {});
        navigate(`/product/${product.id}`);
    };

    return (
        <div className="product-card" onClick={goToDetails} style={{ cursor: 'pointer' }}>
            {pop !== null && pop > 0 && (
                <div className="pop-badge" title="Popularity score">★ {pop}</div>
            )}

            <div className="product-image">
                <img
                    src={thumbnailSrc}
                    alt={productDisplayName || 'Product image'}
                    loading="lazy"
                    className="thumbnail-image"
                />
            </div>

            <div className="product-info">
                <h3 className="product-name">{productDisplayName || 'Unnamed Product'}</h3>
                <p className="product-attr">{baseColor || ''} {size || ''}</p>
                <p className="product-attr">£{price || ''} {size || ''}</p>
            </div>
        </div>
    );
}
