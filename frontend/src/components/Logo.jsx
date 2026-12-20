// petite etiquette dessinee en SVG + le nom
export default function Logo() {
  return (
    <span className="logo">
      <svg width="22" height="28" viewBox="0 0 22 28" aria-hidden="true">
        <path d="M5 0h12l5 5v23H0V5z" fill="#E9CF96" />
        <circle cx="11" cy="7" r="2.6" fill="#1D2733" />
      </svg>
      FoundIt
    </span>
  )
}
