const demoPhotos = {
  '/demo/bike.svg': '/demo/photos/bike.webp',
  '/demo/lamp.svg': '/demo/photos/lamp.webp',
  '/demo/book-math.svg': '/demo/photos/book-math.webp',
  '/demo/book-java.svg': '/demo/photos/book-java.webp',
  '/demo/book-english.svg': '/demo/photos/book-english.webp',
  '/demo/calculator.svg': '/demo/photos/calculator.webp',
}

export function listingImage(url) {
  return Object.hasOwn(demoPhotos, url) ? demoPhotos[url] : url
}
