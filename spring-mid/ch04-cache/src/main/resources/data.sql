insert into product (id, name, price) values (1, '노트북', 1500000), (2, '마우스', 30000)
on conflict (id) do nothing;
