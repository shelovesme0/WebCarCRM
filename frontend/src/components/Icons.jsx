/** Inline stroke icons (16×16 grid, currentColor). Decorative: hidden from screen readers. */
function Icon({ children, size = 16 }) {
  return (
    <svg
      className="icon"
      width={size}
      height={size}
      viewBox="0 0 16 16"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.5"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
    >
      {children}
    </svg>
  )
}

export const CarIcon = (props) => (
  <Icon {...props}>
    <path d="M2 10.5V8.2l1.4-3.4A1.3 1.3 0 0 1 4.6 4h6.8a1.3 1.3 0 0 1 1.2.8L14 8.2v2.3" />
    <path d="M1.8 10.5h12.4v1.7H1.8z" />
    <path d="M3.5 12.2v1.3M12.5 12.2v1.3M2.5 8h11" />
  </Icon>
)
export const SunIcon = (props) => (
  <Icon {...props}>
    <circle cx="8" cy="8" r="3" />
    <path d="M8 1.5v1.3M8 13.2v1.3M1.5 8h1.3M13.2 8h1.3M3.4 3.4l.9.9M11.7 11.7l.9.9M3.4 12.6l.9-.9M11.7 4.3l.9-.9" />
  </Icon>
)
export const MoonIcon = (props) => (
  <Icon {...props}>
    <path d="M13.5 9.6A5.8 5.8 0 1 1 6.4 2.5a4.6 4.6 0 0 0 7.1 7.1z" />
  </Icon>
)
export const CheckIcon = (props) => (
  <Icon {...props}>
    <path d="M3 8.5l3.2 3.2L13 4.8" />
  </Icon>
)
export const SearchIcon = (props) => (
  <Icon {...props}>
    <circle cx="7" cy="7" r="4.5" />
    <path d="M10.4 10.4l3.6 3.6" />
  </Icon>
)
export const MenuIcon = (props) => (
  <Icon {...props}>
    <path d="M2.5 4.5h11M2.5 8h11M2.5 11.5h11" />
  </Icon>
)
export const CloseIcon = (props) => (
  <Icon {...props}>
    <path d="M4 4l8 8M12 4l-8 8" />
  </Icon>
)
export const ChevronLeftIcon = (props) => (
  <Icon {...props}>
    <path d="M10 3.5L5.5 8l4.5 4.5" />
  </Icon>
)
export const ChevronRightIcon = (props) => (
  <Icon {...props}>
    <path d="M6 3.5L10.5 8 6 12.5" />
  </Icon>
)
export const PlusIcon = (props) => (
  <Icon {...props}>
    <path d="M8 3v10M3 8h10" />
  </Icon>
)
export const GridIcon = (props) => (
  <Icon {...props}>
    <rect x="2.5" y="2.5" width="4.5" height="4.5" rx="1" />
    <rect x="9" y="2.5" width="4.5" height="4.5" rx="1" />
    <rect x="2.5" y="9" width="4.5" height="4.5" rx="1" />
    <rect x="9" y="9" width="4.5" height="4.5" rx="1" />
  </Icon>
)
export const CartIcon = (props) => (
  <Icon {...props}>
    <path d="M1.5 2.5h2l1.6 7.5h7.2l1.4-5.5H4.3" />
    <circle cx="6" cy="12.8" r="1" />
    <circle cx="11.5" cy="12.8" r="1" />
  </Icon>
)
export const CalendarIcon = (props) => (
  <Icon {...props}>
    <rect x="2" y="3" width="12" height="11" rx="1.5" />
    <path d="M2 6.5h12M5.5 1.5v3M10.5 1.5v3" />
  </Icon>
)
export const WrenchIcon = (props) => (
  <Icon {...props}>
    <path d="M10.2 2.2a3.3 3.3 0 0 0-3.9 4.4L2.2 10.7a1.4 1.4 0 0 0 2 2l4.1-4.1a3.3 3.3 0 0 0 4.4-3.9l-2 2-1.9-.5-.5-1.9z" />
  </Icon>
)
export const StoreIcon = (props) => (
  <Icon {...props}>
    <path d="M2.5 6.5V13.5h11V6.5" />
    <path d="M1.5 6.5L3 2.5h10l1.5 4z" />
    <path d="M6.5 13.5V10h3v3.5" />
  </Icon>
)
export const LogoutIcon = (props) => (
  <Icon {...props}>
    <path d="M6 2.5H3.5a1 1 0 0 0-1 1v9a1 1 0 0 0 1 1H6" />
    <path d="M10.5 11L13.5 8l-3-3M13.5 8H6" />
  </Icon>
)
