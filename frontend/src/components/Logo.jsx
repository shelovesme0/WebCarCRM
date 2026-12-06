import { Link } from 'react-router-dom'
import { CarIcon } from './Icons.jsx'

/** Brand mark: accent square with a car icon and the product name. */
export default function Logo({ to = '/', onClick }) {
  return (
    <Link to={to} className="logo" onClick={onClick}>
      <span className="logo__mark">
        <CarIcon />
      </span>
      WebCarCRM
    </Link>
  )
}
