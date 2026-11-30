const element = id => document.getElementById(id);
let token = null;
const message = text => { element('message').textContent = text; };

function signOut() {
    token = null;
    element('profile').textContent = '';
    element('games').replaceChildren();
    element('subscription').textContent = '';
    element('game').reset();
    element('member').hidden = true;
    element('guest').hidden = false;
}

async function api(path, method = 'GET', data) {
    const headers = {};
    if (token) headers.Authorization = 'Bearer ' + token;
    const options = { method, headers, cache: 'no-store' };
    if (data !== undefined) {
        headers['Content-Type'] = 'application/json';
        options.body = JSON.stringify(data);
    }
    const response = await fetch(path, options);
    if (response.status === 204) return;
    const result = await response.json().catch(() => ({}));
    if (!response.ok) {
        if (response.status === 401 && token) {
            signOut();
            throw new Error('Please sign in again.');
        }
        if (response.status === 403) throw new Error('Administrator access required.');
        throw new Error(result.message || 'Request failed (' + response.status + ').');
    }
    return result;
}

async function refreshGames() {
    const games = await api('/api/games');
    element('games').replaceChildren();
    for (const game of games) {
        const item = document.createElement('li');
        item.textContent = '#' + game.id + ' — ' + game.title + ' (' + game.genre + ')';
        element('games').append(item);
    }
    if (!games.length) {
        const item = document.createElement('li');
        item.textContent = 'No games have been added yet.';
        element('games').append(item);
    }
}

async function refreshSubscription() {
    const subscription = await api('/api/subscriptions/me');
    element('subscription').textContent = subscription.plan
        ? 'Active plan: ' + subscription.plan : 'No active subscription.';
    if (subscription.plan) element('plans').value = subscription.plan;
}

function onSubmit(id, action) {
    element(id).addEventListener('submit', async event => {
        event.preventDefault();
        try { await action(Object.fromEntries(new FormData(event.currentTarget))); }
        catch (error) { message(error.message); }
    });
}

onSubmit('register', async data => {
    await api('/api/auth/register', 'POST', data);
    element('register').reset();
    element('login').elements.email.value = data.email;
    message('Account created. Sign in to continue.');
});
onSubmit('login', async data => {
    token = (await api('/api/auth/login', 'POST', data)).token;
    element('login').reset();
    try {
        const profile = await api('/api/users/me');
        const plans = await api('/api/subscriptions/plans');
        element('plans').replaceChildren(...plans.map(plan => new Option(plan, plan)));
        await refreshGames();
        await refreshSubscription();
        element('profile').textContent = profile.firstName + ' ' + profile.lastName
            + ' — ' + profile.email + ' (account ID: ' + profile.id + ')';
        element('member').hidden = false;
        element('guest').hidden = true;
        message('Signed in.');
    } catch (error) {
        signOut();
        throw error;
    }
});
element('logout').onclick = () => { signOut(); message('Signed out.'); };
onSubmit('plan', async data => {
    await api('/api/subscriptions/me', 'PUT', data);
    await refreshSubscription();
    message('Subscription saved.');
});
element('cancel').onclick = async () => {
    try {
        await api('/api/subscriptions/me', 'DELETE');
        await refreshSubscription();
        message('Subscription canceled.');
    } catch (error) { message(error.message); }
};
onSubmit('game', async ({ id, title, genre }) => {
    await api(id ? '/api/games/' + id : '/api/games', id ? 'PUT' : 'POST', { title, genre });
    element('game').reset();
    await refreshGames();
    message('Game saved.');
});
element('remove').onclick = async () => {
    const id = element('game').elements.id;
    if (!id.value || !id.reportValidity()) { message('Enter a valid game ID.'); return; }
    if (!confirm('Remove game #' + id.value + '?')) return;
    try {
        await api('/api/games/' + id.value, 'DELETE');
        element('game').reset();
        await refreshGames();
        message('Game removed.');
    } catch (error) { message(error.message); }
};
