package org.maxfive.helper.menu;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;

import org.maxfive.R;
import org.maxfive.dialogs.AddToPlaylistDialog;
import org.maxfive.dialogs.DeleteSongsDialog;
import org.maxfive.helper.MusicPlayerRemote;
import org.maxfive.model.Song;

import java.util.List;

public class SongsMenuHelper {
    public static boolean handleMenuClick(@NonNull FragmentActivity activity, @NonNull List<Song> songs, int menuItemId) {
        if (menuItemId == R.id.action_play_next) {
            MusicPlayerRemote.playNext(songs);
            return true;
        } else if (menuItemId == R.id.action_add_to_current_playing) {
            MusicPlayerRemote.enqueue(songs);
            return true;
        } else if (menuItemId == R.id.action_add_to_playlist) {
            AddToPlaylistDialog.create(songs).show(activity.getSupportFragmentManager(), "ADD_PLAYLIST");
            return true;
        } else if (menuItemId == R.id.action_delete_from_device) {
            DeleteSongsDialog.create(songs).show(activity.getSupportFragmentManager(), "DELETE_SONGS");
            return true;
        }
        return false;
    }
}
