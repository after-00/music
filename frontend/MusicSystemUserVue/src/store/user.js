const readSession = (key, fallback = null) => {
    const raw = window.sessionStorage.getItem(key);
    return raw == null ? fallback : JSON.parse(raw);
};

const user = {
    state: {
        userId: '',
        username: '',
        avator: '',
        role: null,
    },
    getters: {
        userId: state => {
            return state.userId || readSession('userId', '');
        },
        username: state => {
            return state.username || readSession('username', '');
        },
        avator: state => {
            return state.avator || readSession('avator', '');
        },
        role: state => {
            return state.role === null ? readSession('role', null) : state.role;
        }
    },
    mutations: {
        setUserId: (state, userId) => {
            state.userId = userId;
            window.sessionStorage.setItem('userId', JSON.stringify(userId));
        },
        setUsername: (state, username) => {
            state.username = username;
            window.sessionStorage.setItem('username', JSON.stringify(username));
        },
        setAvator: (state, avator) => {
            state.avator = avator;
            window.sessionStorage.setItem('avator', JSON.stringify(avator));
        },
        setRole: (state, role) => {
            state.role = role;
            window.sessionStorage.setItem('role', JSON.stringify(role));
        },
        clearUserInfo: state => {
            state.userId = '';
            state.username = '';
            state.avator = '';
            state.role = null;
            ['userId', 'username', 'avator', 'role'].forEach(key => {
                window.sessionStorage.removeItem(key);
            });
        }
    }
};

export default user;
