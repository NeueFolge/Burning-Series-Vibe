(function() {
    const requestedLang = (typeof window.__mimasuLang === "string" ? window.__mimasuLang : "").toLowerCase();
    if (requestedLang === "en") {
        const englishBox = Array.from(document.querySelectorAll("button.link-box[data-play-url]"))
            .find(b => b.getAttribute("data-language-label") === "Englisch" || b.querySelector("use[href='#icon-flag-english']"));
        const player = document.getElementById("player-iframe");
        if (englishBox && player) {
            const target = new URL(englishBox.dataset.playUrl, window.location.href).href;
            if (player.src !== target) {
                englishBox.click();
            }
        }
    }

    // BurningSeries structure
    const hosterTabs = document.getElementsByClassName("hoster-tabs");
    let activeHoster = null;
    if ((hosterTabs !== null && hosterTabs !== undefined) && hosterTabs.length > 0) {
        const activeTabs = hosterTabs[0].getElementsByClassName("active");
        if ((activeTabs !== null && activeTabs !== undefined) && activeTabs.length > 0) {
            const hosters = activeTabs[0].getElementsByTagName("a");
            if ((hosters !== null && hosters !== undefined) && hosters.length > 0) {
                activeHoster = hosters[0].getAttribute("href");
            }
        }
    }

    const hosterPlayers = document.getElementsByClassName("hoster-player");
    if ((hosterPlayers !== null && hosterPlayers !== undefined) && hosterPlayers.length > 0) {
        const player = hosterPlayers[0];
        const links = player.getElementsByTagName("a");
        if ((links !== null && links !== undefined) && links.length > 0) {
            const link = links[0].getAttribute("href");
            return {href: activeHoster, url: link, embed: false};
        } else {
            const frames = player.getElementsByTagName("iframe");
            if ((frames !== null && frames !== undefined) && frames.length > 0) {
                const link = frames[0].getAttribute("src");
                return {href: activeHoster, url: link, embed: true};
            } else {
                return null;
            }
        }
    }

    // SerienStream structure: player is an external iframe on the episode page
    // Check both src and data-src (lazy-loaded iframes set src via JS)
    const currentHost = window.location.host;
    const allIframes = document.querySelectorAll("iframe");
    for (let i = 0; i < allIframes.length; i++) {
        const src = allIframes[i].getAttribute("src") || allIframes[i].getAttribute("data-src");
        if (src !== null && src !== undefined && src.trim() !== "") {
            try {
                const iframeUrl = new URL(src, window.location.href);
                if (iframeUrl.host !== currentHost) {
                    const href = window.location.pathname.replace(/^\//, "");
                    return {href: href, url: iframeUrl.href, embed: true};
                }
            } catch(e) {}
        }
    }

    return null;
})();