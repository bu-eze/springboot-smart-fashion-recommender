import React, {useEffect, useMemo, useState} from 'react';
import '/src/css/styles.css';
import MenuBar from './components/MenuBar';
import CategoryBar from './components/CategoryBar';
import ProductGrid from './components/ProductGrid';
import AttributeBar from "./components/AttributeBar.jsx";
import useDebounce from "./hooks/useDebounce.js";
import Pagination from "./components/Pagination.jsx";
import ImageModal from "./components/ImageModal.jsx";
import SearchBar from "./components/SearchBar.jsx";

export default function App() {


    const [productsPage, setProductsPage] = useState(null); // holds response wrapper
    const [categories, setCategories] = useState([]);
    const [selectedCategory, setSelectedCategory] = useState(sessionStorage.getItem('selectedCategory') || 'All');
    const [selectedColor, setSelectedColor] = useState(sessionStorage.getItem('selectedColor') || '');
    const [selectedGender, setSelectedGender] = useState(sessionStorage.getItem('selectedGender') || '');
    const [page, setPage] = useState(0);
    const pageSize = 20;

    const filters = useMemo(
        () => ({
            selectedCategory,
            selectedColor,
            selectedGender,
        }),
        [selectedCategory, selectedColor, selectedGender]
    );

    const debouncedFilters = useDebounce(filters, 300);

    const [modalProduct, setModalProduct] = useState(null);

    useEffect(() => {
        sessionStorage.setItem('selectedCategory', selectedCategory);
        sessionStorage.setItem('selectedColor', selectedColor);
        sessionStorage.setItem('selectedGender', selectedGender);
        // reset to first page on filter change
        setPage(prev => (prev !== 0 ? 0 : prev));
    }, [selectedCategory, selectedColor, selectedGender]);

    useEffect(() => {
        const params = new URLSearchParams();
        params.set('page', page);
        params.set('size', pageSize);

        if (debouncedFilters.selectedCategory && debouncedFilters.selectedCategory !== 'All') {
            params.set('category', debouncedFilters.selectedCategory);
        }
        if (debouncedFilters.selectedColor) params.set('color', debouncedFilters.selectedColor);
        if (debouncedFilters.selectedGender) params.set('gender', debouncedFilters.selectedGender);

        fetch(`http://localhost:8080/products?${params.toString()}`)
            .then(res => res.json())
            .then(data => {
                setProductsPage(data);

                if (categories.length === 0) {
                    // derive categories from meta if needed; fallback to extracting from items
                    const cats = ['All', ...new Set(data.items.map(p => p.category || 'None'))];
                    setCategories(cats);
                }
            });
    }, [debouncedFilters, page]);

    const products = productsPage ? productsPage.items : [];


    return (
        <div className="app-container">
            <MenuBar />
            <div className="content-container">
                <header>
                    <h1 className="page-title">Jovis Collections</h1>
                </header>
                <div>
                   {/* <SearchBar
                        item={products} //todo: add the search bar
                    />*/}
                </div>
                <CategoryBar
                    categories={categories}
                    selected={selectedCategory}
                    onSelect={setSelectedCategory}
                />

                {/*todo: coming to this*/}
               {/* <AttributeBar
                    label="Color"
                    // options={['', 'Red', 'Blue', 'Green']}
                    options={colors}
                    selected={selectedColor}
                    onSelect={setSelectedColor}
                />
                <AttributeBar
                    label="Gender"
                    // options={['', 'S', 'M', 'L', 'XL']}
                    options={sex}
                    selected={selectedGender}
                    onSelect={setSelectedGender()}
                />*/}


                <div style={{ backgroundColor: '#e0f7ff', padding: '10px', borderRadius: '8px' }}>
                    <ProductGrid products={products} onClickImage={setModalProduct} />
                </div>

                {productsPage && (

                    <Pagination
                        page={productsPage.page}
                        totalPages={productsPage.totalPages}
                        onPrev={() => setPage(p => Math.max(0, p - 1))}
                        onNext={() =>
                            setPage(p => Math.min(productsPage.totalPages - 1, p + 1))
                        }
                        setPage={setPage}
                    />

                    /*<div className="pagination">
                        <button onClick={() => setPage(p => Math.max(0, p - 1))} disabled={page === 0}>
                            Previous
                        </button>
                        <span>
              Page {productsPage.page + 1} of {productsPage.totalPages}
            </span>
                        <button
                            onClick={() => setPage(p => Math.min(productsPage.totalPages - 1, p + 1))}
                            disabled={page >= productsPage.totalPages - 1}
                        >
                            Next
                        </button>
                    </div>*/
                    )}

                {modalProduct && (
                    <ImageModal
                        product={modalProduct}
                        onClose={() => setModalProduct(null)}
                    />
                )}

            </div>
        </div>
    );
}