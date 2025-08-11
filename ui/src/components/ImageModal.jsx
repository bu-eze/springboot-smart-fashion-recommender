
import React, { useEffect } from 'react';
import '/src/css/styles.css';

/**
 * Displays the full-size image in a popup overlay.
 */
export default function ImageModal({ product, onClose }) {

    const thumbnailSrc = product.thumbnailUrl
        ? `${product.thumbnailUrl + '.jpg'}`
        : '/images/no-image.png';

    const fullSrc = product.imageUrl
        ? `${product.imageUrl + '.jpg'}`
        : thumbnailSrc;

    useEffect(() => {
        const handleKey = e => e.key === 'Escape' && onClose();
        window.addEventListener('keydown', handleKey);
        return () => window.removeEventListener('keydown', handleKey);
    }, [onClose]);

    return (
        <div className="modal-overlay" onClick={onClose}>
            <div className="modal-content" role="dialog" aria-modal="true" onClick={e => e.stopPropagation()}>
                <button className="modal-close" onClick={onClose} aria-label="Close">×</button>
                <img src={fullSrc} alt={product.name} className="full-image-modal" />
            </div>
        </div>
    );
}