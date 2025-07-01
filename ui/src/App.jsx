import React, { useEffect, useState } from 'react';
import '/src/css/styles.css';
import MenuBar from './components/MenuBar';
import CategoryBar from './components/CategoryBar';
import ProductGrid from './components/ProductGrid';

export default function App() {
    const [products, setProducts] = useState([]);
    const [filtered, setFiltered] = useState([]);
    const [categories, setCategories] = useState([]);
    const [selectedCategory, setSelectedCategory] = useState(
        sessionStorage.getItem('selectedCategory') || 'All'
    );

    useEffect(() => {
        fetch('http://localhost:8080/products')
            .then(res => res.json())
            .then(data => {
                setProducts(data);
                setFiltered(data);
                const cats = ['All', ...new Set(data.map(p => p.category || 'None'))];
                setCategories(cats);
            });
    }, []);

    useEffect(() => {
        sessionStorage.setItem('selectedCategory', selectedCategory);
        if (selectedCategory === 'All') setFiltered(products);
        else
            setFiltered(
                products.filter(
                    p => (p.category || 'None').toLowerCase() === selectedCategory.toLowerCase()
                )
            );

        console.log({ categories, selectedCategory, filtered });
    }, [selectedCategory, products]);

    return (
        <div className="app-container">
            <MenuBar />
            <div className="content-container">
                <header>
                    <h1 className="page-title">Our Collections</h1>
                </header>
                <CategoryBar
                    categories={categories}
                    selected={selectedCategory}
                    onSelect={setSelectedCategory}
                />
                <ProductGrid products={filtered} />
            </div>
        </div>
    );
}