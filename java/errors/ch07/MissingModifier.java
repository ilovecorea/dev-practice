// 7편 「permits와 하위 타입의 수식어」
// Polygon 에 final, sealed, non-sealed 가운데 아무것도 붙이지 않았다.
sealed interface Shape permits Polygon {}

class Polygon implements Shape {}
