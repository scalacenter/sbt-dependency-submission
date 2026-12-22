import sbt._

object Developers {
  val adpi2: Developer = Developer(
    "adpi2",
    "Adrien Piquerez",
    "adrien.piquerez@gmail.com",
    uri("https://github.com/adpi2/")
  )

  val all = List(adpi2)
}
