import { Link } from 'react-router-dom';
import { ArrowRight } from 'lucide-react';
import { Title } from '../components/UI';

const FEATURES = [
  {
    icon: '🍜',
    title: 'Local favourites',
    description: 'Discover approved restaurants, explore full menus, and filter veg or non-veg dishes.',
  },
  {
    icon: '⏱️',
    title: 'Track every order',
    description: 'Follow your meal from kitchen confirmation through pickup and doorstep delivery.',
  },
  {
    icon: '🛡️',
    title: 'Simple & secure',
    description: 'Role-based accounts powered by Spring Cloud Gateway, JWT auth, and dedicated microservices.',
  },
];

export default function HomePage() {
  return (
    <>
      <section className="hero">
        <div className="container herogrid">
          <div>
            <small>GOOD FOOD. GOOD MOOD.</small>
            <h1>
              Your next <em>great meal</em> is waiting.
            </h1>
            <p>
              Discover local restaurants, order your favourites, and let SwiftBite bring
              happiness straight to your doorstep.
            </p>
            <div className="hero-actions">
              <Link className="btn primary big" to="/restaurants">
                Explore restaurants <ArrowRight size={18} />
              </Link>
              <Link className="btn hero-ghost big" to="/register">
                Create account
              </Link>
            </div>
          </div>

          <div className="foodart" aria-hidden="true">
            <aside>
              🔥 Freshly prepared
              <br />
              <small>Made to order</small>
            </aside>
            <aside>
              🛵 On its way!
              <br />
              <small>Live status updates</small>
            </aside>
          </div>
        </div>
      </section>

      <section className="container section">
        <Title tag="WHY SWIFTBITE" title="Cravings, meet convenience." />
        <div className="features">
          {FEATURES.map((feature) => (
            <article className="card" key={feature.title}>
              <h2>
                {feature.icon} {feature.title}
              </h2>
              <p>{feature.description}</p>
            </article>
          ))}
        </div>
      </section>
    </>
  );
}
