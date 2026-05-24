create table users (
    id bigserial primary key,
    name varchar(100) not null,
    email varchar(150) not null unique,
    created_at timestamptz not null
);

create table accounts (
    id bigserial primary key,
    name varchar(80) not null,
    balance numeric(19, 2) not null,
    user_id bigint not null,
    created_at timestamptz not null,
    constraint fk_accounts_user foreign key (user_id) references users (id)
);

create unique index uk_accounts_name_user on accounts (name, user_id);

create table categories (
    id bigserial primary key,
    name varchar(80) not null,
    type varchar(20) not null,
    user_id bigint not null,
    created_at timestamptz not null,
    constraint fk_categories_user foreign key (user_id) references users (id)
);

create unique index uk_categories_name_user on categories (name, user_id);

create table payment_methods (
    id bigserial primary key,
    name varchar(80) not null,
    type varchar(20) not null,
    account_id bigint not null,
    user_id bigint not null,
    created_at timestamptz not null,
    constraint fk_payment_methods_account foreign key (account_id) references accounts (id),
    constraint fk_payment_methods_user foreign key (user_id) references users (id)
);

create unique index uk_payment_methods_name_user on payment_methods (name, user_id);

create table transactions (
    id bigserial primary key,
    description varchar(120) not null,
    amount numeric(19, 2) not null,
    type varchar(20) not null,
    transaction_date date not null,
    category_id bigint not null,
    account_id bigint not null,
    payment_method_id bigint not null,
    user_id bigint not null,
    created_at timestamptz not null,
    constraint fk_transactions_category foreign key (category_id) references categories (id),
    constraint fk_transactions_account foreign key (account_id) references accounts (id),
    constraint fk_transactions_payment_method foreign key (payment_method_id) references payment_methods (id),
    constraint fk_transactions_user foreign key (user_id) references users (id)
);

create index idx_transactions_user_date on transactions (user_id, transaction_date);
create index idx_transactions_account on transactions (account_id);
create index idx_transactions_category on transactions (category_id);

create table budgets (
    id bigserial primary key,
    name varchar(80) not null,
    amount_limit numeric(19, 2) not null,
    budget_month integer not null,
    budget_year integer not null,
    category_id bigint not null,
    user_id bigint not null,
    created_at timestamptz not null,
    constraint fk_budgets_category foreign key (category_id) references categories (id),
    constraint fk_budgets_user foreign key (user_id) references users (id),
    constraint ck_budgets_month check (budget_month between 1 and 12),
    constraint ck_budgets_year check (budget_year >= 1900)
);

create unique index uk_budgets_name_month_year_user on budgets (name, budget_month, budget_year, user_id);

create table telegram_user_links (
    id bigserial primary key,
    chat_id bigint not null unique,
    telegram_username varchar(120),
    user_id bigint not null,
    created_at timestamptz not null,
    constraint fk_telegram_user_links_user foreign key (user_id) references users (id)
);

create table telegram_link_codes (
    id bigserial primary key,
    code varchar(6) not null unique,
    user_id bigint not null,
    expires_at timestamptz not null,
    used boolean not null,
    created_at timestamptz not null,
    constraint fk_telegram_link_codes_user foreign key (user_id) references users (id)
);
