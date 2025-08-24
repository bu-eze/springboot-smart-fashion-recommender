/*
import React from 'react';
import '../css/styles.css';
import {useNavigate} from "react-router-dom";

export default function ProductCard({product, onClickImage}) {

    const navigate = useNavigate();

    const {productDisplayName, baseColor, size} = product;

    const thumbnailSrc = product.thumbnailUrl
        ? `${product.thumbnailUrl}`
        : '/images/no-image.png';

    const pop = Number.isFinite(Number(product?.popularityScore))
        ? Math.round(Number(product.popularityScore))
        : null;

    const track = (type) => {
        if (!product?.id) return;
        fetch(`http://localhost:8080/products/${product.id}/event?type=${type}`, {
            method: 'POST'
        }).catch(() => {}); // fire-and-forget
    };

    const handleImageClick = () => {
        track('click');
        onClickImage && onClickImage(product);
    };

   /!* const handleBuy = (e) => {
        e.stopPropagation();
        track('purchase');
        // Optional app-side hooks
        onBuy && onBuy(product);
        onAddToCart && onAddToCart(product);
    };*!/


    const goToDetails = () => {
        // optional: track click
        fetch(`http://localhost:8080/products/${product.id}/event?type=click`, { method: 'POST' })
            .catch(() => {});
        navigate(`/product/${product.id}`);
    };

    return (
            <div className="product-card" onClick={goToDetails} style={{ cursor: 'pointer' }}>

                {pop !== null && pop > 0 && (
                    <div className="pop-badge" title="Popularity score">★ {pop}</div>
                )}

                {/!*<div
                    className="product-image"
                    onClick={() => {
                        // fire-and-forget; no blocking
                        fetch(`http://localhost:8080/products/${product.id}/event?type=click`, { method: 'POST' })
                            .catch(() => {});
                        onClickImage &&  onClickImage(product);
                    }}
                    // onClick={() => onClickImage(product)}
                    style={{cursor: 'pointer'}}
                >

                    <div className="product-image">
                        {imageUrl ? (
                            <img
                                src={thumbnailSrc}
                                alt={product.productDisplayName}
                                loading="lazy"
                                className={'thumbnail-image'}
                            />
                        ) : (
                            <div className="no-image">No Image</div>
                        )}
                    </div>
                </div>*!/}

                <div className="product-image" onClick={handleImageClick} style={{ cursor: 'pointer' }}>
                    <img
                        src={thumbnailSrc}
                        alt={product?.name || 'Product image'}
                        loading="lazy"
                        className="thumbnail-image"
                    />
                </div>

                <div className="product-info">
                    <h2 className="product-name">{productDisplayName || 'Unnamed Product'}</h2>
                    <p className="product-attr">{baseColor || ''} {size || ''}</p>
                    {/!*<div className="product-price">£{price}</div>*!/}

                    {/!*<div className="card-actions">*!/}
                    {/!*    <button className="btn btn-buy" onClick={handleBuy}>Buy</button>*!/}
                        {/!* If you prefer separate Add to cart, uncomment below:
          <button
            className="btn btn-cart"
            onClick={(e) => { e.stopPropagation(); track('purchase'); onAddToCart && onAddToCart(product); }}
          >
            Add to cart
          </button>
          *!/}
                    {/!*</div>*!/}
                </div>

            </div>
    );
}*/


import React from 'react';
// import '../css/styles.css';
import { useNavigate } from "react-router-dom";

export default function ProductCard({ product }) {
    const navigate = useNavigate();

    const { productDisplayName, baseColor, size } = product;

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
                <h2 className="product-name">{productDisplayName || 'Unnamed Product'}</h2>
                <p className="product-attr">{baseColor || ''} {size || ''}</p>
            </div>
        </div>
    );
}
