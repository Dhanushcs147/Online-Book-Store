-- ============================================================
--   Online Bookstore – Seed Data
-- ============================================================


TRUNCATE TABLE books;

-- ── Most Read Books Worldwide ────────────────────────────────
REPLACE INTO books (title, author, description, price, stock, category, cover_image, isbn, rating) VALUES
('The Great Gatsby',        'F. Scott Fitzgerald',  'The iconic novel of the Jazz Age, featuring the original 1925 "Celestial Eyes" cover art.', 499.00, 50, 'Classic',  'https://upload.wikimedia.org/wikipedia/commons/7/7a/The_Great_Gatsby_Cover_1925_Retouched.jpg',  '9780743273565', 4.50),
('To Kill a Mockingbird',    'Harper Lee',           'The unforgettable novel of childhood and the crisis of conscience. Original 1960 first edition cover.', 599.00, 40, 'Classic',  'https://upload.wikimedia.org/wikipedia/commons/4/4f/To_Kill_a_Mockingbird_%28first_edition_cover%29.jpg',  '9780061120084', 4.80),
('1984',                    'George Orwell',        'A chilling prophecy about the future. Stark, iconic original 1949 first edition cover.', 399.00, 60, 'Dystopia', 'https://www.penguin.co.uk/_next/image?url=https%3A%2F%2Fcdn.penguin.co.uk%2Fdam-assets%2Fbooks%2F9780141036144%2F9780141036144-jacket-large.jpg&w=614&q=100',  '9780451524935', 4.70),
('The Catcher in the Rye',   'J.D. Salinger',        'The classic story of Holden Caulfield, featuring the original 1951 cover illustration.', 449.00, 35, 'Classic',  'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR26YAixXttfDXsZE7By8ZJSkAoquRJWMqf6n-1GhokeHS66imluslH-5KP3bJHiQ9-8dxGu3mLi8aXFwkgrLjJmItAQG8IyPf7ctOcSjU&s=10',  '9780316769174', 4.20),
('Pride and Prejudice',      'Jane Austen',          'The 1894 "Peacock Edition" cover, one of the most beautiful illustrations of Austen''s masterpiece.', 299.00, 45, 'Romance',  'https://upload.wikimedia.org/wikipedia/commons/1/17/PrideAndPrejudiceTitlePage.jpg',  '9780141439518', 4.60),
('The Hobbit',               'J.R.R. Tolkien',       'Featuring the original 1937 dust jacket illustration personally designed and painted by J.R.R. Tolkien.', 699.00, 55, 'Fantasy',  'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcR-yHsQ1pwfe8iJO1yBuVSNijee_lr5VQ5zHp3RjfjLBVARcs10gcmCco6z_a9ETLMNanqqMiSaCiqx_ctAZioOo0pKWx7ACIi0JzmylT8&s=10',  '9780547928227', 4.90),
('Harry Potter and the Philosopher''s Stone', 'J.K. Rowling', 'The original 1997 UK first edition cover that launched the global phenomenon.', 799.00, 70, 'Fantasy',  'https://upload.wikimedia.org/wikipedia/en/6/6b/Harry_Potter_and_the_Philosopher%27s_Stone_Book_Cover.jpg', '9780590353427', 4.85),
('The Alchemist',           'Paulo Coelho',         'The mystical story of Santiago, an Andalusian shepherd boy searching for treasure.', 349.00, 48, 'Fiction',  'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRsdpIjn28zWGc0t3N6b9VRdO3LpGkR9bv9IsYeGZdqgRtRAfDrI6Giw5BsfB2ZjyzRIIdVvzWIzWFBZfAMma43pV1sCiTO-0hNx1DfdWM&s=10',  '9780062315007', 4.55),
('Animal Farm',             'George Orwell',        'A satirical allegorical novella, featuring the classic 1945 first edition cover.', 299.00, 42, 'Classic',  'https://upload.wikimedia.org/wikipedia/commons/f/fb/Animal_Farm_-_1st_edition.jpg',  '9780451526342', 4.60),
('The Diary of a Young Girl', 'Anne Frank',          'The poignant writings of a teenage girl in hiding during the Nazi occupation. Original 1947 cover.', 399.00, 38, 'Non-Fiction', 'https://m.media-amazon.com/images/S/compressed.photo.goodreads.com/books/1560816565i/48855.jpg',  '9780553296983', 4.90),
('Dune',                     'Frank Herbert',        'The epic space opera masterpiece, featuring the original 1965 first edition cover.', 899.00, 35, 'Sci-Fi',   'https://m.media-amazon.com/images/S/compressed.photo.goodreads.com/books/1555447414i/44767458.jpg', '9780441172719', 4.75),
('Don Quixote',             'Miguel de Cervantes',  'The story of the noble from La Mancha who decides to become a knight-errant.', 699.00, 20, 'Classic',  'https://m.media-amazon.com/images/I/813JpsGOpiL._UF1000,1000_QL80_.jpg', '9780060934347', 4.70),
('A Tale of Two Cities',    'Charles Dickens',      'Set in London and Paris before and during the French Revolution.', 499.00, 30, 'Classic',  'https://m.media-amazon.com/images/I/81i3P6C4CAL._UF1000,1000_QL80_.jpg', '9780141439600', 4.65),
('The Little Prince',       'Antoine de Saint-Exupéry', 'A poetic tale with watercolor illustrations by the author.', 349.00, 45, 'Children', 'https://upload.wikimedia.org/wikipedia/en/0/05/Littleprince.JPG', '9780156012195', 4.90);



-- Admin user is created programmatically on startup by DataInitializer.java
-- (ensures correct BCrypt password encoding)
