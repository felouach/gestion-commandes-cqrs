import React, { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import Keycloak from 'keycloak-js';
import './style.css';

const keycloak = new Keycloak({
    url: import.meta.env.VITE_KEYCLOAK_URL || 'http://localhost:8089',
    realm: 'commandes',
    clientId: 'commandes-web',
});

const currency = new Intl.NumberFormat('fr-MA', { style: 'currency', currency: 'MAD' });
const orderStatuses = {
    CREATED: ['ACTIVATED', 'ABANDONED'],
    ACTIVATED: ['PREPARING', 'ABANDONED'],
    PREPARING: ['SHIPPED'],
    SHIPPED: ['DELIVERED'],
};
const statusNames = {
    CREATED: 'Créée', ACTIVATED: 'Activée', ABANDONED: 'Abandonnée',
    PREPARING: 'En préparation', SHIPPED: 'Expédiée', DELIVERED: 'Livrée',
    AVAILABLE: 'Disponible', OUT_OF_STOCK: 'Rupture',
    IN_PRODUCTION: 'En production', DISCONTINUED: 'Abandon',
};

async function api(path, options = {}) {
    await keycloak.updateToken(30);
    const response = await fetch(path, {
        ...options,
        cache: 'no-store',
        headers: {
            Authorization: `Bearer ${keycloak.token}`,
            ...(options.body && { 'Content-Type': 'application/json' }),
        },
    });
    if (!response.ok) {
        const error = new Error(`La requête a échoué (HTTP ${response.status}).`);
        error.status = response.status;
        throw error;
    }
    return response.status === 204 ? null : response.json();
}

const emptyLine = () => ({ key: crypto.randomUUID(), productId: '', quantity: 1, discount: 0 });

function RecordForm({ title, children, onSubmit, label = 'Enregistrer' }) {
    const [pending, setPending] = useState(false);
    const [message, setMessage] = useState('');
    async function submit(event) {
        event.preventDefault();
        const form = event.currentTarget;
        setPending(true);
        setMessage('');
        try {
            await onSubmit(Object.fromEntries(new FormData(form)));
            form.reset();
            setMessage('Enregistrement confirmé.');
        } catch (error) {
            setMessage(error.message);
        } finally {
            setPending(false);
        }
    }
    return (
        <form onSubmit={submit} className="panel">
            <h2>{title}</h2>
            {children}
            <button disabled={pending}>{pending ? 'Enregistrement…' : label}</button>
            <p className="message" role="status">{message}</p>
        </form>
    );
}

function SelectRecord({ name, label, options, value, onChange }) {
    return (
        <label>{label}
            <select required name={name} value={value} onChange={onChange}>
                <option value="">Sélectionner</option>
                {options.map(({ id, name: text }) => <option key={id} value={id}>{text}</option>)}
            </select>
        </label>
    );
}

function OrderForm({ customers, products, create }) {
    const [lines, setLines] = useState(() => [emptyLine()]);
    function edit(key, field, value) {
        setLines(current => current.map(line => line.key === key ? { ...line, [field]: value } : line));
    }
    return (
        <RecordForm title="Nouvelle commande" label="Créer la commande" onSubmit={async values => {
            await create('/api/orders', { ...values, lines: lines.map(({ productId, quantity, discount }) => ({
                productId, quantity: Number(quantity), discount: Number(discount),
            })) });
            setLines([emptyLine()]);
        }}>
            <SelectRecord label="Client" name="customerId" options={customers} />
            <label>Date de livraison<input name="deliveryDate" type="date" required /></label>
            <label>Adresse de livraison<input name="deliveryAddress" required /></label>
            <fieldset>
                <legend>Lignes de commande</legend>
                {lines.map(line => (
                    <div className="order-line" key={line.key}>
                        <SelectRecord label="Produit" options={products.filter(product => product.status === 'AVAILABLE')}
                            value={line.productId} onChange={event => edit(line.key, 'productId', event.target.value)} />
                        <label>Quantité<input required type="number" min="1" value={line.quantity}
                            onChange={event => edit(line.key, 'quantity', event.target.value)} /></label>
                        <label>Remise (%)<input required type="number" min="0" max="100" step="0.01" value={line.discount}
                            onChange={event => edit(line.key, 'discount', event.target.value)} /></label>
                        {lines.length > 1 && <button type="button" className="secondary"
                            onClick={() => setLines(current => current.filter(item => item.key !== line.key))}>Retirer</button>}
                    </div>
                ))}
                <button type="button" className="secondary" onClick={() => setLines(current => [...current, emptyLine()])}>
                    Ajouter une ligne
                </button>
            </fieldset>
        </RecordForm>
    );
}

function OrderList({ orders, customers, products, refresh }) {
    const [message, setMessage] = useState('');
    const [pending, setPending] = useState('');
    async function change(id, status) {
        setPending(id);
        try {
            await api(`/api/orders/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) });
            await refresh();
            setMessage('Changement enregistré. La liste se synchronise automatiquement.');
        } catch (error) {
            setMessage(error.message);
        } finally {
            setPending('');
        }
    }
    return (
        <section className="panel">
            <h2>Commandes</h2>
            {orders.length === 0 && <p>Aucune commande enregistrée.</p>}
            {orders.map(order => (
                <details key={order.id}>
                    <summary>
                        <span>{customers.find(customer => customer.id === order.customerId)?.name || order.customerId}</span>
                        <span className="status">{statusNames[order.status]}</span>
                        <strong>{currency.format(order.total)}</strong>
                    </summary>
                    <p>Livraison le {order.deliveryDate} à {order.deliveryAddress}</p>
                    <ul>{order.lines.map(line => (
                        <li key={line.id}>{line.quantity} × {products.find(product => product.id === line.productId)?.name || line.productId}
                            {' · '}{currency.format(line.unitPrice)}{' · Remise '}{line.discount}%</li>
                    ))}</ul>
                    <div className="actions">{orderStatuses[order.status]?.map(status => (
                        <button key={status} type="button" className="secondary" disabled={pending === order.id}
                            onClick={() => change(order.id, status)}>{statusNames[status]}</button>
                    ))}</div>
                </details>
            ))}
            <p className="message" role="status">{message}</p>
        </section>
    );
}

function App() {
    const [tab, setTab] = useState('Commandes');
    const [records, setRecords] = useState({ customers: [], categories: [], products: [], orders: [] });
    const [windows, setWindows] = useState([]);
    const [notice, setNotice] = useState('');
    const [analyticsNotice, setAnalyticsNotice] = useState('');

    async function refresh() {
        try {
            const names = ['customers', 'categories', 'products', 'orders'];
            const results = await Promise.all(names.map(name => api(`/api/${name}?size=100`)));
            setRecords(Object.fromEntries(names.map((name, index) => [name, results[index].content])));
            setNotice('');
        } catch (error) {
            setNotice(error.message);
        }
    }

    useEffect(() => {
        refresh();
        const timer = setInterval(refresh, 4000);
        return () => clearInterval(timer);
    }, []);

    useEffect(() => {
        if (tab !== 'Statistiques') return;
        let active = true;
        const refreshWindows = async () => {
            try {
                const data = await api('/api/analytics/orders');
                if (active) {
                    setWindows(data);
                    setAnalyticsNotice('');
                }
            } catch (error) {
                if (active) setAnalyticsNotice(error.status === 503 ? 'Calcul en cours de démarrage.' : error.message);
            }
        };
        refreshWindows();
        const timer = setInterval(refreshWindows, 5000);
        return () => { active = false; clearInterval(timer); };
    }, [tab]);

    async function create(path, values) {
        const { id } = await api(path, { method: 'POST', body: JSON.stringify(values) });
        for (let attempt = 0; attempt < 8; attempt++) {
            try {
                await api(`${path}/${id}`);
                break;
            } catch (error) {
                if (error.status !== 404) break;
                await new Promise(resolve => setTimeout(resolve, 300));
            }
        }
        await refresh();
    }

    return (
        <>
            <header>
                <div className="header-inner">
                    <h1>Gestion des commandes</h1>
                    <button className="secondary" onClick={() => keycloak.logout({ redirectUri: location.origin })}>
                        Se déconnecter
                    </button>
                </div>
            </header>
            <main>
                <nav aria-label="Navigation principale">
                    {['Commandes', 'Clients', 'Catalogue', 'Statistiques'].map(name => (
                        <button key={name} aria-current={tab === name ? 'page' : undefined} onClick={() => setTab(name)}>{name}</button>
                    ))}
                </nav>
                {notice && <p role="status" className="error">{notice}</p>}
                {tab === 'Commandes' && <div className="grid">
                    <OrderList {...records} refresh={refresh} />
                    <OrderForm customers={records.customers} products={records.products} create={create} />
                </div>}
                {tab === 'Clients' && <div className="grid">
                    <section className="panel">
                        <h2>Clients</h2>
                        {records.customers.length === 0 && <p>Aucun client enregistré.</p>}
                        <ul className="entries">{records.customers.map(customer => (
                            <li key={customer.id}><strong>{customer.name}</strong><span>{customer.email}</span></li>
                        ))}</ul>
                    </section>
                    <RecordForm title="Nouveau client" onSubmit={value => create('/api/customers', value)}>
                        <label>Nom<input name="name" required /></label>
                        <label>Adresse<input name="address" required /></label>
                        <label>E-mail<input name="email" type="email" required /></label>
                        <label>Téléphone<input name="phone" type="tel" required /></label>
                    </RecordForm>
                </div>}
                {tab === 'Catalogue' && <div className="grid">
                    <section className="panel">
                        <h2>Produits</h2>
                        {records.products.length === 0 && <p>Aucun produit enregistré.</p>}
                        <ul className="entries">{records.products.map(product => (
                            <li key={product.id}><strong>{product.name}</strong>
                                <span>{currency.format(product.price)} · {product.stock} en stock · {statusNames[product.status]}</span></li>
                        ))}</ul>
                    </section>
                    <div className="stack">
                        <RecordForm title="Nouvelle catégorie" onSubmit={value => create('/api/categories', value)}>
                            <label>Nom<input name="name" required /></label>
                            <label>Description<input name="description" required /></label>
                        </RecordForm>
                        <RecordForm title="Nouveau produit" onSubmit={value => create('/api/products', {
                            ...value, price: Number(value.price), stock: Number(value.stock),
                        })}>
                            <SelectRecord label="Catégorie" name="categoryId" options={records.categories} />
                            <label>Nom<input name="name" required /></label>
                            <label>Prix<input name="price" type="number" min="0" step="0.01" required /></label>
                            <label>Stock<input name="stock" type="number" min="0" required /></label>
                            <label>État<select name="status">
                                {['AVAILABLE', 'OUT_OF_STOCK', 'IN_PRODUCTION', 'DISCONTINUED'].map(status => (
                                    <option key={status} value={status}>{statusNames[status]}</option>
                                ))}
                            </select></label>
                        </RecordForm>
                    </div>
                </div>}
                {tab === 'Statistiques' && <section className="panel">
                    <h2>Commandes par fenêtre de cinq secondes</h2>
                    {analyticsNotice ? <p role="status">{analyticsNotice}</p> : windows.length ? (
                        <table><thead><tr><th>Début</th><th>Fin</th><th>Commandes</th><th>Total</th></tr></thead>
                            <tbody>{windows.map(window => <tr key={window.start}>
                                <td>{new Date(window.start).toLocaleTimeString('fr-FR')}</td>
                                <td>{new Date(window.end).toLocaleTimeString('fr-FR')}</td>
                                <td>{window.count}</td><td>{currency.format(window.total)}</td>
                            </tr>)}</tbody>
                        </table>
                    ) : <p>Aucune commande au cours des cinq dernières minutes.</p>}
                </section>}
            </main>
        </>
    );
}

const root = createRoot(document.getElementById('root'));
root.render(<main><p role="status">Connexion…</p></main>);
keycloak.init({ onLoad: 'login-required', pkceMethod: 'S256', checkLoginIframe: false })
    .then(() => root.render(<App />))
    .catch(() => root.render(<main><p role="alert">Le service de connexion est indisponible.</p></main>));
