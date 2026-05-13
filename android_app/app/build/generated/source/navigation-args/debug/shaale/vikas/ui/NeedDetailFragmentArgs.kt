package shaale.vikas.ui

import android.os.Bundle
import android.os.Parcelable
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavArgs
import java.io.Serializable
import java.lang.IllegalArgumentException
import java.lang.UnsupportedOperationException
import kotlin.Suppress
import kotlin.jvm.JvmStatic
import shaale.vikas.models.Need

public data class NeedDetailFragmentArgs(
  public val need: Need,
) : NavArgs {
  @Suppress("CAST_NEVER_SUCCEEDS")
  public fun toBundle(): Bundle {
    val result = Bundle()
    if (Parcelable::class.java.isAssignableFrom(Need::class.java)) {
      result.putParcelable("need", this.need as Parcelable)
    } else if (Serializable::class.java.isAssignableFrom(Need::class.java)) {
      result.putSerializable("need", this.need as Serializable)
    } else {
      throw UnsupportedOperationException(Need::class.java.name +
          " must implement Parcelable or Serializable or must be an Enum.")
    }
    return result
  }

  @Suppress("CAST_NEVER_SUCCEEDS")
  public fun toSavedStateHandle(): SavedStateHandle {
    val result = SavedStateHandle()
    if (Parcelable::class.java.isAssignableFrom(Need::class.java)) {
      result.set("need", this.need as Parcelable)
    } else if (Serializable::class.java.isAssignableFrom(Need::class.java)) {
      result.set("need", this.need as Serializable)
    } else {
      throw UnsupportedOperationException(Need::class.java.name +
          " must implement Parcelable or Serializable or must be an Enum.")
    }
    return result
  }

  public companion object {
    @JvmStatic
    @Suppress("DEPRECATION")
    public fun fromBundle(bundle: Bundle): NeedDetailFragmentArgs {
      bundle.setClassLoader(NeedDetailFragmentArgs::class.java.classLoader)
      val __need : Need?
      if (bundle.containsKey("need")) {
        if (Parcelable::class.java.isAssignableFrom(Need::class.java) ||
            Serializable::class.java.isAssignableFrom(Need::class.java)) {
          __need = bundle.get("need") as Need?
        } else {
          throw UnsupportedOperationException(Need::class.java.name +
              " must implement Parcelable or Serializable or must be an Enum.")
        }
        if (__need == null) {
          throw IllegalArgumentException("Argument \"need\" is marked as non-null but was passed a null value.")
        }
      } else {
        throw IllegalArgumentException("Required argument \"need\" is missing and does not have an android:defaultValue")
      }
      return NeedDetailFragmentArgs(__need)
    }

    @JvmStatic
    public fun fromSavedStateHandle(savedStateHandle: SavedStateHandle): NeedDetailFragmentArgs {
      val __need : Need?
      if (savedStateHandle.contains("need")) {
        if (Parcelable::class.java.isAssignableFrom(Need::class.java) ||
            Serializable::class.java.isAssignableFrom(Need::class.java)) {
          __need = savedStateHandle.get<Need?>("need")
        } else {
          throw UnsupportedOperationException(Need::class.java.name +
              " must implement Parcelable or Serializable or must be an Enum.")
        }
        if (__need == null) {
          throw IllegalArgumentException("Argument \"need\" is marked as non-null but was passed a null value")
        }
      } else {
        throw IllegalArgumentException("Required argument \"need\" is missing and does not have an android:defaultValue")
      }
      return NeedDetailFragmentArgs(__need)
    }
  }
}
