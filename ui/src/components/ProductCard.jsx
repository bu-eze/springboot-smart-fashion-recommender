import React from 'react';
import '/src/css/styles.css';

export default function ProductCard({product, onClickImage}) {
    const {productDisplayName, imageUrl, baseColor, size} = product;


    const thumbnailSrc = product.thumbnailUrl
        ? `${product.thumbnailUrl + '.jpg'}`
        : '/images/no-image.png';

    return (
            <div className="product-card">

                <div
                    className="product-image"
                    onClick={() => onClickImage(product)}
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
                </div>
                <div className="product-info">
                    <h2 className="product-name">{productDisplayName || 'Unnamed Product'}</h2>
                    <p className="product-attr">{baseColor || ''} {size || ''}</p>
                    {/*<div className="product-price">£{price}</div>*/}
                </div>

            </div>
    );
}