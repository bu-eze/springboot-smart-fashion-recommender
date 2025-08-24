
// src/components/ImageModal.jsx
import React, {useEffect, useState} from 'react';
import { createPortal } from 'react-dom';
// import '../css/styles.css';

export default function ImageModal({ product, onClose }) {

    const [related, setRelated] = useState([]);

    // Build the full image URL (adjust if your backend exposes /api/images)
    const thumbnailSrc = product.thumbnailUrl
        ? `${product.thumbnailUrl}`
        : '/images/no-image.png';

    const fullSrc = product.imageUrl
        ? `${product.imageUrl}`
        : thumbnailSrc;

    // Close on ESC and lock background scroll while open
    useEffect(() => {
        const onKey = (e) => e.key === 'Escape' && onClose();
        document.addEventListener('keydown', onKey);
        const prev = document.body.style.overflow;
        document.body.style.overflow = 'hidden';
        return () => {
            document.removeEventListener('keydown', onKey);
            document.body.style.overflow = prev;
        };
    }, [onClose]);

    /*const trackPurchase = () => {
        if (!product?.id) return;
        fetch(`http://localhost:8080/products/${product.id}/event?type=purchase`, {
            method: 'POST'
        }).catch(() => {});
        onClose();
    };*/

    useEffect(() => {
        if (product?.id) {
            fetch(`http://localhost:8080/products/${product.id}/related`)
                .then(res => res.json())
                .then(setRelated)
                .catch(() => setRelated([]));
        }
    }, [product]);


    const track = (type) => {
        if (!product?.id) return;
        fetch(`http://localhost:8080/products/${product.id}/event?type=${type}`, {
            method: 'POST'
        }).catch(() => {});
        onClose();
    };

    const handleBuy = (e) => {
        e.stopPropagation();
        track('purchase');
        // Optional app-side hooks

    };

    const node = (
        <div className="modal-overlay" role="dialog" aria-modal="true" onClick={onClose}>
            <div className="modal-content" onClick={(e) => e.stopPropagation()}>
                <button className="modal-close" onClick={onClose} aria-label="Close">×</button>

                {fullSrc ? (
                    <img
                        src={fullSrc}
                        alt={product?.name || 'Product'}
                        className="full-image-modal"
                        onError={(e) => {
                            // show a friendly placeholder if the image 404s
                            e.currentTarget.style.display = 'none';
                            const ph = document.createElement('div');
                            ph.className = 'modal-placeholder';
                            ph.textContent = 'Image not available';
                            e.currentTarget.parentNode.appendChild(ph);
                        }}
                    />
                ) : (
                    <div className="modal-placeholder">Image not available</div>
                )}

                {/*show related*/}
                {related.length > 0 && (
                    <div className="related-section">
                        <h3>Consider similar items</h3>
                        <div className="related-carousel">
                            {related.map(rp => (
                                <div
                                    key={rp.id}
                                    className="related-card"
                                    onClick={() => onSelectRelated(rp)}
                                >
                                    <img
                                        src={rp.thumbnailUrl + '.jpg'}
                                        alt={rp.name}
                                    />
                                    <p>{rp.name}</p>
                                </div>
                            ))}
                        </div>
                    </div>

                )}

                <button className="modal-buy-btn" onClick={handleBuy}>Buy</button>
            </div>
        </div>
    );

    // Render at the document.body level to avoid parent stacking/transform issues
    return createPortal(node, document.body);
}
