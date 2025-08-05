interface FoodCardProps {
    text: string
  }
  
  const FoodCard = ({ text }: FoodCardProps) => {
    return (
      <div className="menu-card">
        <div className="card-overlay">
          <p className="card-text">{text}</p>
        </div>
      </div>
    )
  }
  
  export default FoodCard
  
  