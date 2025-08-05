const Logo = () => {
    return (
      <div className="evercare-logo">
        <svg width="350" height="110" viewBox="0 0 350 110" fill="none" xmlns="http://www.w3.org/2000/svg">
          {/* Sun rays */}
          <g className="sun-rays">
            <path d="M65 15L65 5" stroke="#5ECBF7" strokeWidth="2" strokeLinecap="round" />
            <path d="M48 18L43 9" stroke="#5ECBF7" strokeWidth="2" strokeLinecap="round" />
            <path d="M35 28L26 22" stroke="#5ECBF7" strokeWidth="2" strokeLinecap="round" />
            <path d="M28 43L18 41" stroke="#5ECBF7" strokeWidth="2" strokeLinecap="round" />
            <path d="M30 60L21 65" stroke="#5ECBF7" strokeWidth="2" strokeLinecap="round" />
            <path d="M40 72L37 82" stroke="#5ECBF7" strokeWidth="2" strokeLinecap="round" />
            <path d="M55 77L58 87" stroke="#5ECBF7" strokeWidth="2" strokeLinecap="round" />
            <path d="M72 72L78 80" stroke="#5ECBF7" strokeWidth="2" strokeLinecap="round" />
            <path d="M82 60L92 63" stroke="#5ECBF7" strokeWidth="2" strokeLinecap="round" />
            <path d="M85 43L95 41" stroke="#5ECBF7" strokeWidth="2" strokeLinecap="round" />
            <path d="M80 28L88 20" stroke="#5ECBF7" strokeWidth="2" strokeLinecap="round" />
            <path d="M68 18L73 10" stroke="#5ECBF7" strokeWidth="2" strokeLinecap="round" />
          </g>
  
          {/* Circle and 'e' */}
          <circle cx="65" cy="45" r="20" fill="white" stroke="#5ECBF7" strokeWidth="2" />
          <path
            d="M65 35C61 35 58 38 58 42C58 46 61 49 65 49C69 49 72 46 72 42H64"
            fill="#9966CC"
            stroke="#9966CC"
            strokeWidth="2"
          />
  
          {/* Text */}
          <text x="120" y="50" fontFamily="Arial" fontSize="32" fontWeight="bold" fill="#062a55">
            evercare
          </text>
          <text x="120" y="75" fontFamily="Arial" fontSize="16" fontWeight="bold" fill="#062a55">
            HOSPITAL LEKKI
          </text>
          <text x="120" y="93" fontFamily="Arial" fontSize="14" fontWeight="bold" fill="#5ECBF7">
            CAFETERIA
          </text>
        </svg>
      </div>
    );
  };
  
  export default Logo;
  