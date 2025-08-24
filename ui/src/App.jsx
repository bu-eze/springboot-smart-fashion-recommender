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
import SortAndPriceBar from "./components/SortAndPriceBar.jsx";

export default function App() {


    // state sort
    const [sort, setSort] = useState(sessionStorage.getItem('sort') || '');
    const [minPrice, setMinPrice] = useState(sessionStorage.getItem('minPrice') || '');
    const [maxPrice, setMaxPrice] = useState(sessionStorage.getItem('maxPrice') || '');
    const [applyTick, setApplyTick] = useState(0);

    const [productsPage, setProductsPage] = useState(null); // holds response wrapper
    const [categories, setCategories] = useState([]);
    const [selectedCategory, setSelectedCategory] = useState(sessionStorage.getItem('selectedCategory') || 'All');
    const [selectedColor, setSelectedColor] = useState(sessionStorage.getItem('selectedColor') || '');
    const [selectedGender, setSelectedGender] = useState(sessionStorage.getItem('selectedGender') || '');
    const [page, setPage] = useState(0);
    const pageSize = 24;

    const filters = useMemo(
        () => ({
            selectedCategory,
            selectedColor,
            selectedGender,
        }),
        [selectedCategory, selectedColor, selectedGender]
    );

    const [q, setQ] = React.useState(sessionStorage.getItem('q') || '');

    const debouncedFilters = useDebounce(filters, 300);

    const [modalProduct, setModalProduct] = useState(null);

    // simple debounce so we don’t fetch on every keystroke
    const [debouncedQ, setDebouncedQ] = React.useState(q);
    React.useEffect(() => {
        const t = setTimeout(() => setDebouncedQ(q.trim()), 350);
        return () => clearTimeout(t);
    }, [q]);

    React.useEffect(() => {
        sessionStorage.setItem('q', q);
        // reset to first page when search changes
        setPage(prev => (prev !== 0 ? 0 : prev));
    }, [q]);

    useEffect(() => {
        sessionStorage.setItem('selectedCategory', selectedCategory);
        sessionStorage.setItem('selectedColor', selectedColor);
        sessionStorage.setItem('selectedGender', selectedGender);

        //min and max price
        sessionStorage.setItem('minPrice', minPrice);
        sessionStorage.setItem('maxPrice', maxPrice);

        sessionStorage.setItem('sort', sort);

        // reset to first page on filter change
        setPage(prev => (prev !== 0 ? 0 : prev));
    }, [selectedCategory, selectedColor, selectedGender]);

    //Reset to page 0 on sort change:
    useEffect(() => {
        setPage(prev => (prev !== 0 ? 0 : prev));
    }, [sort]);

    useEffect(() => {

        const controller = new AbortController();
        const params = new URLSearchParams();
        params.set('page', page);
        params.set('size', pageSize);


        if (debouncedFilters.selectedCategory && debouncedFilters.selectedCategory !== 'All') {
            params.set('category', debouncedFilters.selectedCategory);
        }
        if (debouncedFilters.selectedColor) params.set('color', debouncedFilters.selectedColor);
        if (debouncedFilters.selectedGender) params.set('gender', debouncedFilters.selectedGender);

        // sort + price
        if (sort) params.set('sort', sort);
        if (minPrice !== '' && !Number.isNaN(Number(minPrice))) params.set('minPrice', minPrice);
        if (maxPrice !== '' && !Number.isNaN(Number(maxPrice))) params.set('maxPrice', maxPrice);

        if (debouncedQ) params.set('q', debouncedQ);

        fetch(`http://localhost:8080/products?${params.toString()}`, { signal: controller.signal })
            .then(res => res.json())
            .then(data => {
                setProductsPage(data);

                if (categories.length === 0) {
                    // derive categories from meta if needed; fallback to extracting from items
                    const cats = ['All', ...new Set(data.items.map(p => p.category || 'None'))];
                    setCategories(cats);
                }
            })
            .catch(e => {
                if (e.name !== 'AbortError')
                    console.error(e);
            });
        return () => controller.abort();
    }, [debouncedFilters, page, sort, applyTick, debouncedQ]);

    const products = productsPage ? productsPage.items : [];


    return (
        <div className="app-container">
            <MenuBar />
            <div className="content-container">
                <header>
                    <h1 className="page-title">Jovis Collections</h1>
                </header>

                    {/*todo: add the search bar*/}

                <SearchBar value={q} onChange={setQ} />

                   {/* <SearchBar
                        // item={products}
                    />*/}

                    {/*<SortAndPriceBar
                        sort={sort}
                        onSort={(v) => { setSort(v); setPage(0); }}   // change sort → go to page 1
                        minPrice={minPrice}
                        maxPrice={maxPrice}
                        onMinPrice={setMinPrice}
                        onMaxPrice={setMaxPrice}
                        onApply={() => { setPage(0); setApplyTick(t => t + 1); }}
                    />*/}
                    <div className="sort-price-bar">
                        <div className="sort-group">
                            <label htmlFor="sort">Sort</label>
                            <select id="sort" value={sort} onChange={e => setSort(e.target.value)}>
                                <option value="">Default</option>
                                <option value="popularity">Popularity</option>
                                <option value="relevance">Relevance</option>
                                <option value="newest">Newest</option>
                                <option value="oldest">Oldest</option>
                                <option value="price_asc">Price: Low → High</option>
                                <option value="price_desc">Price: High → Low</option>
                            </select>
                        </div>

                        <div className="price-group">
                            <label>Price</label>
                            <input type="number" placeholder="Min" value={minPrice} onChange={e => setMinPrice(e.target.value)} />
                            <span className="dash">—</span>
                            <input type="number" placeholder="Max" value={maxPrice} onChange={e => setMaxPrice(e.target.value)} />
                            <button className="apply" onClick={() => { setPage(0); setApplyTick(t => t + 1); }}>Apply</button>
                        </div>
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


                <div style={{ backgroundColor: '#fafcfd', padding: '20px', borderRadius: '8px' }}>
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