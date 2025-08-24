/*

import React, { useEffect, useState, useMemo } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
// import '../css/styles.css';

export default function ProductDetails() {
    const { id } = useParams();
    const navigate = useNavigate();
    const [product, setProduct] = useState(null);
    const [related, setRelated] = useState([]);
    const [loading, setLoading] = useState(true);

    // Fetch product + related
    useEffect(() => {
        let alive = true;
        async function load() {
            setLoading(true);
            try {
                const [pRes, rRes] = await Promise.all([
                    fetch(`http://localhost:8080/products/${id}`),
                    fetch(`http://localhost:8080/products/${id}/related`)
                ]);
                const p = await pRes.json();
                const r = await rRes.json();
                if (!alive) return;
                setProduct(p);
                setRelated(Array.isArray(r) ? r : []);
            } catch {
                if (alive) {
                    setProduct(null);
                    setRelated([]);
                }
            } finally {
                if (alive) setLoading(false);
            }
        }
        load();
        return () => { alive = false; };
    }, [id]);

    const fullSrc = useMemo(() => {
        if (!product) return '';
        return product.imageUrl
            ? `${product.imageUrl}`
            : (product.thumbnailUrl ? `${product.thumbnailUrl}` : '/images/no-image.png');
    }, [product]);

    const handleBuy = async () => {
        if (!product?.id) return;
        try {
            await fetch(`http://localhost:8080/products/${product.id}/event?type=purchase`, { method: 'POST' });
        } catch {/!**!/}
        // TODO: integrate real cart/checkout – for now just navigate back
        navigate(-1);
    };

    const openRelated = (p) => navigate(`/product/${p.id}`);

    if (loading) return <div className="page-loading">Loading…</div>;
    if (!product) return <div className="page-error">Product not found.</div>;
    return (
        <div className="product-details">
            <div className="details-main">
                <div className="details-image-wrap">
                    <img src={fullSrc} alt={product.productDisplayName} className="details-image" />
                </div>

                <div className="details-info">
                    <h1 className="details-title">{product.productDisplayName}</h1>
                    <div className="details-meta">
                        {/!*<div><strong>Price:</strong> ₦{product.price}</div>*!/}
                        {product.color && <div><strong>Color:</strong> {product.baseColor}</div>}
                        {/!*{product.size && <div><strong>Size:</strong> {product.size}</div>}*!/}
                        {product.gender && <div><strong>Gender:</strong> {product.gender}</div>}
                        {product.category && <div><strong>Category:</strong> {product.category}</div>}
                    </div>

                    <button className="btn btn-buy big" onClick={handleBuy}>Buy</button>
                </div>
            </div>

            {related.length > 0 && (
                <div className="related-section">
                    <h3>Related Products</h3>
                    <div className="related-carousel">
                        {related.map(r => {
                            const thumb = r.thumbnailUrl ? `${r.thumbnailUrl}` :
                                (r.imageUrl ? `${r.imageUrl}` : '/images/no-image.png');
                            // Optional lightweight explanation using attribute overlap
                            /!*const reason =
                                [r.category === product.category && 'same category',
                                    r.baseColor && product.baseColor && r.baseColor.toLowerCase() === product.baseColor.toLowerCase() && 'matching colour',
                                    r.gender && product.gender && r.gender === product.gender && 'same gender line']
                                    .filter(Boolean)
                                    .join(' • ');

                            return (
                                <div key={r.id} className="related-card" onClick={() => openRelated(r)}>
                                    <img src={thumb} alt={r.productDisplayName} />
                                    <p className="related-name" title={r.productDisplayName}>{r.productDisplayName}</p>
                                    {reason && <p className="related-reason">Because: {reason}</p>}
                                </div>
                            );*!/

                            const reasons = [
                                r.category === product.category && 'same category',
                                r.baseColor && product.baseColor && r.baseColor.toLowerCase() === product.baseColor.toLowerCase() && 'matching colour',
                                r.gender && product.gender && r.gender === product.gender && 'same gender line'
                            ].filter(Boolean);

                            return (
                                <div key={r.id} className="related-card" onClick={() => openRelated(r)}>
                                    <img src={thumb} alt={r.productDisplayName} />
                                    <p className="related-name" title={r.productDisplayName}>
                                        {r.productDisplayName}
                                    </p>

                                    {/!*{reasons.length > 0 && (
                                        <div className="related-reasons">
                                            <p>Because:</p>
                                            {reasons.map((reason, idx) => (
                                                <p key={idx} className={`reason reason-${idx}`}>
                                                    {reason}
                                                </p>
                                            ))}
                                        </div>
                                    )}*!/}
                                    {reasons.length > 0 && (
                                        <div className="related-reasons">
                                            <div className="related-because">Because:</div>
                                            <ul className="reasons-list">
                                                {reasons.map((reason, idx) => (
                                                    <li key={idx} className="reason">{reason}</li>
                                                ))}
                                            </ul>
                                        </div>
                                    )}

                                </div>
                            );

                        })}
                    </div>
                </div>
            )}
        </div>
    );
}
*/

// src/pages/ProductDetails.jsx
import React, { useEffect, useState, useMemo } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import '../css/styles.css';

export default function ProductDetails() {
    const { id } = useParams();
    const navigate = useNavigate();
    const [product, setProduct] = useState(null);
    const [related, setRelated] = useState([]);
    const [loading, setLoading] = useState(true);

    // Fetch product + related
    useEffect(() => {
        let alive = true;
        async function load() {
            setLoading(true);
            try {
                const [pRes, rRes] = await Promise.all([
                    fetch(`http://localhost:8080/products/${id}`),
                    fetch(`http://localhost:8080/products/${id}/related`)
                ]);
                const p = await pRes.json();
                const r = await rRes.json();
                if (!alive) return;
                setProduct(p);
                setRelated(Array.isArray(r) ? r : []);
            } catch {
                if (alive) {
                    setProduct(null);
                    setRelated([]);
                }
            } finally {
                if (alive) setLoading(false);
            }
        }
        load();
        return () => { alive = false; };
    }, [id]);

    const fullSrc = useMemo(() => {
        if (!product) return '';
        return product.imageUrl
            ? `${product.imageUrl}`
            : (product.thumbnailUrl ? `${product.thumbnailUrl}` : '/images/no-image.png');
    }, [product]);

    const handleBuy = async () => {
        if (!product?.id) return;
        try {
            await fetch(`http://localhost:8080/products/${product.id}/event?type=purchase`, { method: 'POST' });
        } catch {/**/}
        navigate(-1);
    };

    const openRelated = (p) => navigate(`/product/${p.id}`);

    if (loading) return <div className="page-loading">Loading…</div>;
    if (!product) return <div className="page-error">Product not found.</div>;

    return (
        <div className="product-details">
            <div className="details-main">
                <div className="details-image-wrap">
                    <img src={fullSrc} alt={product.productDisplayName} className="details-image" />
                </div>

                <div className="details-info">
                    <h1 className="details-title">{product.productDisplayName}</h1>
                    <div className="details-meta">
                        {product.baseColor && <div><strong>Color:</strong> {product.baseColor}</div>}
                        {product.gender && <div><strong>Gender:</strong> {product.gender}</div>}
                        {product.category && <div><strong>Category:</strong> {product.category}</div>}
                    </div>

                    <button className="btn big btn-buy" onClick={handleBuy}>Buy</button>
                </div>
            </div>

            {related.length > 0 && (
                <div className="related-section">
                    <h3>Related Products</h3>

                    <div className="related-carousel">
                        {related.map(r => {
                            const thumb = r.thumbnailUrl
                                ? `${r.thumbnailUrl}`
                                : (r.imageUrl ? `${r.imageUrl}` : '/images/no-image.png');

                            const reasons = [
                                r.category === product.category && 'same category',
                                r.baseColor && product.baseColor && r.baseColor.toLowerCase() === product.baseColor.toLowerCase() && 'matching colour',
                                r.gender && product.gender && r.gender === product.gender && 'same gender line'
                            ].filter(Boolean);

                            return (
                                <div key={r.id} className="related-card" onClick={() => openRelated(r)}>
                                    <img src={thumb} alt={r.productDisplayName} />
                                    <p className="related-name" title={r.productDisplayName}>{r.productDisplayName}</p>

                                    {reasons.length > 0 && (
                                        <div className="related-reasons">
                                            <span className="related-because">Because:</span>
                                            <div className="reasons-list">
                                                {reasons.map((reason, idx) => (
                                                    <div key={idx} className="reason">{reason}</div>
                                                ))}
                                            </div>
                                        </div>
                                    )}
                                </div>
                            );
                        })}
                    </div>
                </div>
            )}
        </div>
    );
}


