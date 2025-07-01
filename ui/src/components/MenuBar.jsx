import React from 'react';
import '../css/styles.css';

export default function MenuBar() {
    const menuItems = ['Home', 'Product', 'Service', 'Shop', 'Blog', 'Order Product', 'Contact Us'];

    return (
        <nav className="navbar">
            <div className="navbar-container">
                <div className="navbar-logo">BrandLogo</div>
                <ul className="navbar-menu">
                    {menuItems.map(item => (
                        <li key={item} className="navbar-item">
                            <a href="#">{item}</a>
                        </li>
                    ))}
                </ul>
            </div>
        </nav>
    );
}