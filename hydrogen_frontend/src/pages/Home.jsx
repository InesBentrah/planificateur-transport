import { Link } from 'react-router-dom'

const Home = () => {
    return (
    <div className="w-full h-full flex flex-col items-center justify-center">
        <h1 className="text-3xl font-bold" >Welcome to the Hydrogen Project</h1>
        <p>This is the home page of your React application.</p>
        <nav>
          <Link to="/">Home</Link> |{' '}
          <Link to="/info">Info</Link>
        </nav>
    </div>
    );
};

export default Home;