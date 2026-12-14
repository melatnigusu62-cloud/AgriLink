import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import heroImg from '../../assets/hero-agriculture.jpg';
import aboutImg from '../../assets/about-marketplace.jpg';
import { productApi } from '../../api/productApi';
import { FormField } from '../../components/FormField';
import { ProductCard } from '../../components/ProductCard';
import { useAuth } from '../../context/AuthContext';
import { homeRouteForRole } from '../../routes/ProtectedRoute';
import { validateEmail } from '../../utils/formatters';

const CATEGORIES = [
  {
    name: 'Cereals and Grains',
    description: 'Staple highland and lowland grains including teff, maize, wheat, barley, and sorghum.',
    icon: (
      <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
        <path d="M12 2v20M12 6c-3 0-5-2-5-4 3 0 5 2 5 4zM12 6c3 0 5-2 5-4-3 0-5 2-5 4zM12 12c-3 0-5-2-5-4 3 0 5 2 5 4zM12 12c3 0 5-2 5-4-3 0-5 2-5 4zM12 18c-3 0-5-2-5-4 3 0 5 2 5 4zM12 18c3 0 5-2 5-4-3 0-5 2-5 4z" />
      </svg>
    ),
  },
  {
    name: 'Fruits',
    description: 'Fresh orchard and seasonal produce supplied directly by local growers and cooperatives.',
    icon: (
      <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
        <path d="M12 7c3.5 0 6 2.6 6 6.5 0 4.2-2.8 7.5-6 7.5s-6-3.3-6-7.5C6 9.6 8.5 7 12 7z" />
        <path d="M12 7c0-2.5 1.5-4.5 4-5" />
      </svg>
    ),
  },
  {
    name: 'Vegetables',
    description: 'Farm-fresh red onions, potatoes, tomatoes, peppers, and seasonal market vegetables.',
    icon: (
      <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
        <path d="M12 21c-4.5 0-7-3-7-7 0-3.5 2.5-6.5 7-9 4.5 2.5 7 5.5 7 9 0 4-2.5 7-7 7z" />
        <path d="M12 5V2M9 4l3 1 3-1" />
      </svg>
    ),
  },
  {
    name: 'Pulses and Legumes',
    description: 'Protein-rich dried chickpeas, lentils, fava beans, and haricot beans in bulk or retail.',
    icon: (
      <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
        <ellipse cx="8.5" cy="9" rx="3.5" ry="5" />
        <ellipse cx="15.5" cy="15" rx="3.5" ry="5" />
      </svg>
    ),
  },
  {
    name: 'Oilseeds',
    description: 'Quality oilseed crops such as sesame, niger seed, flaxseed, and sunflower harvests.',
    icon: (
      <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
        <circle cx="12" cy="12" r="4" />
        <path d="M12 2v4M12 18v4M2 12h4M18 12h4M4.9 4.9l2.8 2.8M16.3 16.3l2.8 2.8M19.1 4.9l-2.8 2.8M7.7 16.3l-2.8 2.8" />
      </svg>
    ),
  },
  {
    name: 'Other Agricultural Products',
    description: 'Natural forest honey, dairy products, spices, and other farm-origin commodities.',
    icon: (
      <svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
        <path d="M4 11h16l-1.5 9h-13L4 11z" />
        <path d="M8 11V7a4 4 0 0 1 8 0v4" />
      </svg>
    ),
  },
];

const STEPS = [
  {
    num: '01',
    title: 'Create an Account',
    desc: 'Register on AgriLink as a buyer or agricultural seller in minutes.',
    icon: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
        <path d="M16 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
        <circle cx="8.5" cy="7" r="4" />
        <line x1="20" y1="8" x2="20" y2="14" />
        <line x1="23" y1="11" x2="17" y2="11" />
      </svg>
    ),
  },
  {
    num: '02',
    title: 'Explore Products',
    desc: 'Browse available agricultural products by category, price, and location.',
    icon: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
        <circle cx="11" cy="11" r="8" />
        <line x1="21" y1="21" x2="16.65" y2="16.65" />
      </svg>
    ),
  },
  {
    num: '03',
    title: 'Place an Order',
    desc: 'Select products from a supplier, review quantities, and submit your order.',
    icon: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
        <circle cx="9" cy="21" r="1" />
        <circle cx="20" cy="21" r="1" />
        <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6" />
      </svg>
    ),
  },
  {
    num: '04',
    title: 'Manage Orders',
    desc: 'Track order status updates, transaction history, and notifications in one place.',
    icon: (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
        <polyline points="9 11 12 14 22 4" />
        <path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11" />
      </svg>
    ),
  },
];

const ABOUT_POINTS = [
  'Connect agricultural producers and customers directly.',
  'Simplify agricultural product ordering with structured purchase requests.',
  'Make product discovery easier across categories, prices, and localities.',
  'Improve communication and transparency between buyers and sellers.',
  'Provide a centralized platform for managing agricultural orders and history.',
];

const BENEFITS = [
  {
    title: 'Convenient Product Ordering',
    desc: 'Assemble multi-item purchase requests per seller without scattered calls or informal messages.',
  },
  {
    title: 'Easy Product Discovery',
    desc: 'Filter agricultural commodities by keyword, category, price range, and region in seconds.',
  },
  {
    title: 'Centralized Order Management',
    desc: 'Follow every order through explicit statuses with a complete, auditable status history.',
  },
  {
    title: 'Improved Buyer-Seller Connection',
    desc: 'Review verified seller profiles, available stock quantities, and clear unit pricing upfront.',
  },
  {
    title: 'Accessible Agricultural Marketplace',
    desc: 'Clean, responsive browser access tailored for farmers, suppliers, and buyers on any device.',
  },
];

export function LandingPage() {
  const { isAuthenticated, token, role } = useAuth();
  const navigate = useNavigate();

  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [authPromptOpen, setAuthPromptOpen] = useState(false);
  const [liveProducts, setLiveProducts] = useState([]);
  const [productsLoading, setProductsLoading] = useState(false);

  const [contact, setContact] = useState({ name: '', email: '', subject: '', message: '' });
  const [contactErrors, setContactErrors] = useState({});
  const [contactSent, setContactSent] = useState('');

  useEffect(() => {
    if (!isAuthenticated || !token) {
      setLiveProducts([]);
      return;
    }
    const controller = new AbortController();
    setProductsLoading(true);
    productApi
      .search(token, { size: 6, sortBy: 'createdAt', sortDir: 'desc' }, controller.signal)
      .then((res) => setLiveProducts(res?.items || []))
      .catch(() => setLiveProducts([]))
      .finally(() => setProductsLoading(false));
    return () => controller.abort();
  }, [isAuthenticated, token]);

  const handleExploreProducts = () => {
    if (isAuthenticated) {
      navigate('/products');
    } else {
      setAuthPromptOpen(true);
    }
  };

  const handleContactSubmit = (e) => {
    e.preventDefault();
    const errs = {};
    if (contact.name.trim().length < 2) errs.name = 'Please enter your name.';
    if (!validateEmail(contact.email)) errs.email = 'Please enter a valid email address.';
    if (contact.subject.trim().length < 3) errs.subject = 'Please enter a subject.';
    if (contact.message.trim().length < 10) errs.message = 'Message must be at least 10 characters.';
    setContactErrors(errs);
    setContactSent('');
    if (Object.keys(errs).length > 0) return;

    setContactSent(
      `Thank you, ${contact.name.trim()}. Your message ("${contact.subject.trim()}") has been recorded for review; sign in to interact directly with sellers or administrators.`
    );
    setContact({ name: '', email: '', subject: '', message: '' });
  };

  return (
    <div className="landing-page">
      {/* Public Navigation Bar */}
      <header className="landing-nav-wrap">
        <div className="landing-container landing-nav">
          <a href="#home" className="landing-logo" aria-label="AgriLink Home">
            <span className="landing-logo-badge" aria-hidden="true">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.1" strokeLinecap="round" strokeLinejoin="round">
                <path d="M12 2v20M12 7c-3.5 0-6-2.5-6-5 3.5 0 6 2.5 6 5zM12 13c3.5 0 6-2.5 6-5-3.5 0-6 2.5-6 5z" />
              </svg>
            </span>
            <span>AgriLink</span>
          </a>

          <button
            type="button"
            className="landing-mobile-toggle"
            onClick={() => setMobileMenuOpen((v) => !v)}
            aria-label="Toggle navigation menu"
            aria-expanded={mobileMenuOpen}
          >
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round" aria-hidden="true">
              <line x1="3" y1="6" x2="21" y2="6" />
              <line x1="3" y1="12" x2="21" y2="12" />
              <line x1="3" y1="18" x2="21" y2="18" />
            </svg>
          </button>

          <nav className={`landing-nav-links${mobileMenuOpen ? ' is-open' : ''}`} aria-label="Public Navigation">
            <a href="#home" onClick={() => setMobileMenuOpen(false)}>Home</a>
            <a href="#about" onClick={() => setMobileMenuOpen(false)}>About Us</a>
            <a href="#products" onClick={() => setMobileMenuOpen(false)}>Products</a>
            <a href="#how-it-works" onClick={() => setMobileMenuOpen(false)}>How It Works</a>
            <a href="#contact" onClick={() => setMobileMenuOpen(false)}>Contact Us</a>
            <div className="landing-nav-cta">
              {isAuthenticated ? (
                <Link to={homeRouteForRole(role)} className="btn btn-primary btn-sm">
                  Go to Workspace
                </Link>
              ) : (
                <>
                  <Link to="/login" className="btn btn-sm landing-btn-outline">
                    Sign In
                  </Link>
                  <Link to="/register" className="btn btn-primary btn-sm">
                    Register
                  </Link>
                </>
              )}
            </div>
          </nav>
        </div>
      </header>

      {/* Hero Section */}
      <section id="home" className="landing-hero">
        <div className="landing-container landing-hero-grid">
          <div className="landing-hero-copy">
            <span className="landing-eyebrow">Agricultural Product Information &amp; Ordering</span>
            <h1>Connecting Farmers and Buyers, One Order at a Time.</h1>
            <p>
              AgriLink is an agricultural product ordering platform that connects farmers, agricultural suppliers,
              and customers through a convenient digital marketplace. Discover agricultural products, place orders,
              and manage your purchases in one place.
            </p>
            <div className="landing-hero-actions">
              <button type="button" className="btn btn-primary landing-cta-lg" onClick={handleExploreProducts}>
                Explore Products
              </button>
              <Link to={isAuthenticated ? homeRouteForRole(role) : '/register'} className="btn landing-cta-lg landing-btn-dark-outline">
                Get Started
              </Link>
            </div>
            {authPromptOpen && !isAuthenticated ? (
              <div className="landing-auth-prompt" role="alert">
                <strong>Sign in required to browse live seller listings</strong>
                <p>
                  Live agricultural product quantities, prices, and ordering require an authenticated buyer or seller
                  session.
                </p>
                <div className="landing-auth-prompt-actions">
                  <Link to="/login" className="btn btn-primary btn-sm">Sign In</Link>
                  <Link to="/register" className="btn btn-secondary btn-sm">Create Account</Link>
                  <button type="button" className="btn btn-secondary btn-sm" onClick={() => setAuthPromptOpen(false)}>
                    Dismiss
                  </button>
                </div>
              </div>
            ) : null}
          </div>
          <div className="landing-hero-media">
            <img
              src={heroImg}
              alt="Fresh agricultural grains, pulses, vegetables, and honey arranged over highland farmland"
              className="landing-hero-img"
            />
          </div>
        </div>
      </section>

      {/* Products & Categories Section */}
      <section id="products" className="landing-section">
        <div className="landing-container">
          <div className="landing-section-head">
            <span className="landing-kicker">Marketplace Catalogue</span>
            <h2>Agricultural Product Categories</h2>
            <p>
              Explore diverse farm commodities organized into clear categories so buyers can compare offerings and
              submit structured purchase requests.
            </p>
          </div>

          <div className="landing-cat-grid">
            {CATEGORIES.map((cat) => (
              <div key={cat.name} className="landing-cat-card">
                <div className="landing-icon-badge">{cat.icon}</div>
                <h3>{cat.name}</h3>
                <p>{cat.description}</p>
              </div>
            ))}
          </div>

          {isAuthenticated ? (
            <div className="landing-live-products">
              <div className="landing-live-head">
                <h3>Available Listings from the Database</h3>
                <Link to="/products" className="btn btn-primary btn-sm">View Full Catalogue</Link>
              </div>
              {productsLoading ? (
                <p style={{ color: 'var(--muted)' }}>Loading live agricultural products...</p>
              ) : liveProducts.length > 0 ? (
                <div className="grid-cards">
                  {liveProducts.map((p) => (
                    <ProductCard key={p.id} product={p} />
                  ))}
                </div>
              ) : (
                <p style={{ color: 'var(--muted)' }}>No active products are currently listed in the database.</p>
              )}
            </div>
          ) : (
            <div className="landing-catalog-banner">
              <div>
                <strong>Want to view live seller inventory and unit prices?</strong>
                <p>Sign in or register a free AgriLink account to search live agricultural products and place orders.</p>
              </div>
              <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
                <Link to="/login" className="btn btn-primary btn-sm">Sign In to Browse</Link>
                <Link to="/register" className="btn btn-secondary btn-sm">Register Now</Link>
              </div>
            </div>
          )}
        </div>
      </section>

      {/* How It Works Section */}
      <section id="how-it-works" className="landing-section landing-section-alt">
        <div className="landing-container">
          <div className="landing-section-head">
            <span className="landing-kicker">Simple Workflow</span>
            <h2>How AgriLink Works</h2>
            <p>Four structured steps from discovery to order completion.</p>
          </div>
          <div className="landing-steps-grid">
            {STEPS.map((step) => (
              <div key={step.num} className="landing-step-card">
                <div className="landing-step-top">
                  <span className="landing-step-num">{step.num}</span>
                  <span className="landing-icon-badge">{step.icon}</span>
                </div>
                <h3>{step.title}</h3>
                <p>{step.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* About AgriLink Section */}
      <section id="about" className="landing-section">
        <div className="landing-container landing-about-grid">
          <div className="landing-about-media">
            <img
              src={aboutImg}
              alt="Farmers inspecting freshly harvested grain and vegetables in woven market baskets"
              className="landing-about-img"
            />
          </div>
          <div>
            <span className="landing-kicker">About AgriLink</span>
            <h2>Structured Digital Commerce for Agriculture</h2>
            <p>
              AgriLink is an Agricultural Product Information and Ordering System designed to replace fragmented
              phone calls and informal market inquiries with a dependable, centralized catalogue and ordering workflow.
            </p>
            <ul className="landing-about-list">
              {ABOUT_POINTS.map((point) => (
                <li key={point}>{point}</li>
              ))}
            </ul>
          </div>
        </div>
      </section>

      {/* Benefits Section */}
      <section id="benefits" className="landing-section landing-section-alt">
        <div className="landing-container">
          <div className="landing-section-head">
            <span className="landing-kicker">Why Choose AgriLink</span>
            <h2>Key Platform Benefits</h2>
            <p>Built for transparent agricultural commerce between producers, suppliers, and buyers.</p>
          </div>
          <div className="landing-benefits-grid">
            {BENEFITS.map((b) => (
              <div key={b.title} className="landing-benefit-card">
                <div className="landing-benefit-accent" aria-hidden="true" />
                <h3>{b.title}</h3>
                <p>{b.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Contact Section */}
      <section id="contact" className="landing-section">
        <div className="landing-container landing-contact-wrap">
          <div className="landing-section-head" style={{ marginBottom: 24 }}>
            <span className="landing-kicker">Get In Touch</span>
            <h2>Contact Us</h2>
            <p>Have questions about AgriLink or onboarding agricultural products? Send us a message below.</p>
          </div>
          <div className="card landing-contact-card">
            {contactSent ? <div className="alert alert-success" role="status">{contactSent}</div> : null}
            <form onSubmit={handleContactSubmit} noValidate>
              <div className="landing-form-row">
                <FormField id="contact-name" label="Name" error={contactErrors.name}>
                  <input
                    id="contact-name"
                    value={contact.name}
                    onChange={(e) => setContact((c) => ({ ...c, name: e.target.value }))}
                    placeholder="Your full name"
                  />
                </FormField>
                <FormField id="contact-email" label="Email" error={contactErrors.email}>
                  <input
                    id="contact-email"
                    type="email"
                    value={contact.email}
                    onChange={(e) => setContact((c) => ({ ...c, email: e.target.value }))}
                    placeholder="you@example.com"
                  />
                </FormField>
              </div>
              <FormField id="contact-subject" label="Subject" error={contactErrors.subject}>
                <input
                  id="contact-subject"
                  value={contact.subject}
                  onChange={(e) => setContact((c) => ({ ...c, subject: e.target.value }))}
                  placeholder="Inquiry topic"
                />
              </FormField>
              <FormField id="contact-message" label="Message" error={contactErrors.message}>
                <textarea
                  id="contact-message"
                  rows={4}
                  value={contact.message}
                  onChange={(e) => setContact((c) => ({ ...c, message: e.target.value }))}
                  placeholder="Write your question or inquiry..."
                />
              </FormField>
              <button type="submit" className="btn btn-primary">Send Message</button>
            </form>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="landing-footer">
        <div className="landing-container landing-footer-grid">
          <div>
            <div className="landing-logo" style={{ marginBottom: 10 }}>
              <span className="landing-logo-badge" aria-hidden="true">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.1" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M12 2v20M12 7c-3.5 0-6-2.5-6-5 3.5 0 6 2.5 6 5zM12 13c3.5 0 6-2.5 6-5-3.5 0-6 2.5-6 5z" />
                </svg>
              </span>
              <span>AgriLink</span>
            </div>
            <p className="landing-footer-desc">
              Agricultural Product Information and Ordering System connecting farmers, suppliers, and buyers in one
              structured marketplace.
            </p>
          </div>
          <div>
            <h4>Quick Links</h4>
            <ul className="landing-footer-links">
              <li><a href="#home">Home</a></li>
              <li><a href="#about">About Us</a></li>
              <li><a href="#products">Products</a></li>
              <li><a href="#how-it-works">How It Works</a></li>
              <li><a href="#contact">Contact Us</a></li>
              <li><Link to="/login">Sign In</Link></li>
              <li><Link to="/register">Register</Link></li>
            </ul>
          </div>
          <div>
            <h4>Product Categories</h4>
            <ul className="landing-footer-links">
              {CATEGORIES.map((c) => (
                <li key={c.name}><a href="#products">{c.name}</a></li>
              ))}
            </ul>
          </div>
        </div>
        <div className="landing-footer-bottom">
          <div className="landing-container">
            &copy; {new Date().getFullYear()} AgriLink &mdash; Agricultural Product Information and Ordering System. All rights reserved.
          </div>
        </div>
      </footer>
    </div>
  );
}
