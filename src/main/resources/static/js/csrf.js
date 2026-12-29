(function () {
    const nativeFetch = window.fetch.bind(window);

    function readCookie(name) {
        const prefix = name + "=";
        const item = document.cookie.split("; ").find(value => value.startsWith(prefix));
        return item ? decodeURIComponent(item.slice(prefix.length)) : "";
    }

    window.fetch = function (input, init) {
        const method = ((init && init.method) || "GET").toUpperCase();
        if (!["GET", "HEAD", "OPTIONS", "TRACE"].includes(method)) {
            const token = readCookie("XSRF-TOKEN");
            const headers = new Headers((init && init.headers) || {});
            if (token) {
                headers.set("X-XSRF-TOKEN", token);
            }
            init = Object.assign({}, init || {}, {
                headers: headers,
                credentials: "same-origin"
            });
        }
        return nativeFetch(input, init);
    };
})();
