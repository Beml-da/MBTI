// Apply the saved appearance before the app and its styles are rendered.
(() => {
  let theme = 'dark'
  try {
    const savedTheme = localStorage.getItem('personality-planet-theme')
    if (savedTheme === 'light' || savedTheme === 'dark') theme = savedTheme
  } catch {
    // Private browsing can make local storage unavailable.
  }
  document.documentElement.dataset.theme = theme
  document.documentElement.style.colorScheme = theme
  document.documentElement.style.backgroundColor = theme === 'dark' ? '#0b0b10' : '#f8f9fd'
  document.querySelector('meta[name="theme-color"]')?.setAttribute(
    'content', theme === 'dark' ? '#0b0b10' : '#f8f9fd',
  )
})()
